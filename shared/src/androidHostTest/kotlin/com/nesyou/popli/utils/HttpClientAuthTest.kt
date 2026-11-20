package com.nesyou.popli.utils

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.constants.NetworkConstants.BASE_API_URL
import com.nesyou.popli.data.core.utils.throwOnError
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.session.AuthSessionManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.auth.clearAuthTokens
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HttpClientAuthTest {
    @Test
    fun usesCurrentSessionAfterLoginAccountChangeAndLogout() = runBlocking {
        var token: String? = null
        val engine = MockEngine { respond(content = "OK") }
        val client = HttpClient(engine) {
            installApiAuth(loadSession = { UserSession(token = token) }, refresh = { null })
        }
        try {
            client.get("${BASE_API_URL}products/1")
            token = "first-session"
            client.get("${BASE_API_URL}products/1")
            token = "second-session"
            client.get("${BASE_API_URL}products/1")
            token = null
            client.get("${BASE_API_URL}products/1")
            token = " "
            client.get("${BASE_API_URL}products/1")

            assertEquals(
                expected = listOf(null, "Bearer first-session", "Bearer second-session", null, null),
                actual = engine.requestHistory.map { it.headers[HttpHeaders.Authorization] },
            )
        } finally {
            client.close()
        }
    }

    @Test
    fun excludesLoginRegistrationAndOtherOrigins() = runBlocking {
        val engine = MockEngine { request ->
            if (request.headers[HttpHeaders.Authorization] == null) {
                respond(
                    content = "Unauthorized",
                    status = HttpStatusCode.Unauthorized,
                    headers = headersOf(HttpHeaders.WWWAuthenticate, "Bearer"),
                )
            } else {
                respond(content = "OK")
            }
        }
        val client = HttpClient(engine) {
            installApiAuth(
                loadSession = { UserSession(token = "session-token") },
                refresh = { error("Unexpected refresh") },
            )
        }
        try {
            val apiUrl = Url(BASE_API_URL)
            val urls = listOf(
                "${BASE_API_URL}auth/login",
                "${BASE_API_URL}auth/register",
                "${BASE_API_URL}auth/refresh",
                "${BASE_API_URL}auth/logout",
                "https://example.com/api/v1/products/1",
                "http://${apiUrl.host}:12345/api/v1/products/1",
                "https://${apiUrl.host}/api/v1/products/1",
            )
            urls.forEach { client.get(it) }
            assertEquals(urls.size, engine.requestHistory.size)
            engine.requestHistory.forEach {
                assertNull(it.headers[HttpHeaders.Authorization])
            }
            listOf("auctions/1", "products/1").forEach { path ->
                client.get("$BASE_API_URL$path")
                assertEquals("Bearer session-token", engine.requestHistory.last().headers[HttpHeaders.Authorization])
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun lateUnauthorizedRequestDoesNotRetryWithAnotherSessionsRefreshedToken() = runBlocking {
        val firstSession = UserSession(token = "first-access", sessionId = "first")
        val secondSession = UserSession(token = "second-access", sessionId = "second")
        var session = firstSession
        val firstRequestSent = CompletableDeferred<Unit>()
        val rejectFirstRequest = CompletableDeferred<Unit>()
        val engine = MockEngine { request ->
            when (request.headers[HttpHeaders.Authorization]) {
                "Bearer first-access" -> {
                    firstRequestSent.complete(Unit)
                    rejectFirstRequest.await()
                    respond(content = "Unauthorized", status = HttpStatusCode.Unauthorized)
                }
                "Bearer second-access" ->
                    respond(content = "Unauthorized", status = HttpStatusCode.Unauthorized)
                "Bearer refreshed-access" -> respond(content = "OK")
                else -> error("Unexpected Authorization header")
            }
        }
        val client = HttpClient(engine) {
            installApiAuth(
                loadSession = { session },
                refresh = {
                    assertEquals(secondSession, session)
                    session = session.copy(token = "refreshed-access")
                    session.token
                },
            )
        }
        try {
            withTimeout(5_000) {
                val firstRequest = async { client.get("${BASE_API_URL}products/1") }
                firstRequestSent.await()
                session = secondSession
                client.clearAuthTokens()
                assertEquals(HttpStatusCode.OK, client.get("${BASE_API_URL}products/2").status)
                rejectFirstRequest.complete(Unit)
                assertEquals(HttpStatusCode.Unauthorized, firstRequest.await().status)
                assertEquals(3, engine.requestHistory.size)
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun lateUnauthorizedResponseFromSameSessionRetriesWithoutAnotherRefresh() = runBlocking {
        val session = MutableStateFlow(
            UserSession(token = "old-access", refreshToken = "old-refresh", sessionId = "session"),
        )
        val manager = AuthSessionManager(object : DataStore<UserSession> {
            override val data = session
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                transform(session.value).also { session.value = it }
        })
        val secondRequestSent = CompletableDeferred<Unit>()
        val rejectSecondRequest = CompletableDeferred<Unit>()
        val refreshRequests = AtomicInteger()
        val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
        val client = HttpClient(MockEngine { request ->
            val auth = request.headers[HttpHeaders.Authorization]
            when {
                request.url.encodedPath.endsWith("/auth/refresh") -> {
                    assertNull(auth)
                    assertEquals(1, refreshRequests.incrementAndGet())
                    val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                    assertEquals("""{"refreshToken":"old-refresh"}""", body)
                    respond(
                        content = """{"success":true,"data":{"accessToken":"next-access","refreshToken":"next-refresh","expiresIn":900}}""",
                        headers = jsonHeaders,
                    )
                }
                auth == "Bearer old-access" -> {
                    if (request.url.encodedPath.endsWith("/products/2")) {
                        secondRequestSent.complete(Unit)
                        rejectSecondRequest.await()
                    }
                    respond(content = "Unauthorized", status = HttpStatusCode.Unauthorized)
                }
                else -> {
                    assertEquals("Bearer next-access", auth)
                    assertEquals("next-refresh", session.value.refreshToken)
                    respond(content = "OK")
                }
            }
        }) {
            defaultRequest {
                url(BASE_API_URL)
                contentType(ContentType.Application.Json)
            }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            HttpResponseValidator { validateResponse { it.throwOnError() } }
            installApiAuth(loadSession = manager::current, refresh = manager::refresh)
        }
        try {
            withTimeout(5_000) {
                val secondRequest = async { client.get("products/2") }
                secondRequestSent.await()
                assertEquals(HttpStatusCode.OK, client.get("products/1").status)
                rejectSecondRequest.complete(Unit)
                assertEquals(HttpStatusCode.OK, secondRequest.await().status)
            }
            assertEquals(1, refreshRequests.get())
            assertEquals("next-access", session.value.token)
            assertEquals("next-refresh", session.value.refreshToken)
        } finally {
            client.close()
        }
    }
}
