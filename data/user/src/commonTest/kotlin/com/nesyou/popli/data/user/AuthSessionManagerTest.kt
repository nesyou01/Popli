package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.utils.throwOnError
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.session.AuthSessionManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AuthSessionManagerTest {
    private val session = UserSession(token = "access", refreshToken = "refresh", sessionId = "session")
    private val stored = MutableStateFlow(session)
    private val store = object : DataStore<UserSession> {
        override val data = stored
        override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
            transform(stored.value).also { stored.value = it }
    }
    private val sessionManager = AuthSessionManager(store)

    @Test
    fun rejectedRefreshClearsSession() = runBlocking {
        client {
            respond(
                content = "",
                status = HttpStatusCode.Unauthorized,
            )
        }.use { client ->
            assertNull(sessionManager.refresh(httpClient = client, oldRefreshToken = session.refreshToken))
            assertEquals(UserSession(), sessionManager.current())
        }
    }

    @Test
    fun refreshCanBeRetriedAfterConnectionLoss() = runBlocking {
        client {
            throw IllegalStateException("Connection lost")
        }.use { client ->
            assertFailsWith<IllegalStateException> {
                sessionManager.refresh(httpClient = client, oldRefreshToken = session.refreshToken)
            }
            assertEquals(session, sessionManager.current())
        }
        client {
            respond(
                content = """{"success":true,"data":{"accessToken":"updated","refreshToken":"rotated"}}""",
                headers = JsonHeaders,
            )
        }.use { client ->
            assertEquals("updated", sessionManager.refresh(httpClient = client, oldRefreshToken = session.refreshToken))
            assertEquals(session.copy(token = "updated", refreshToken = "rotated"), sessionManager.current())
        }
    }

    @Test
    fun logoutClearsSessionWhileRefreshIsInFlight() = runBlocking {
        val refreshStarted = CompletableDeferred<Unit>()
        val releaseRefresh = CompletableDeferred<Unit>()
        val logoutSent = CompletableDeferred<Unit>()
        client { request ->
            if (request.url.encodedPath.endsWith("/auth/logout")) {
                assertEquals(UserSession(), stored.value)
                logoutSent.complete(Unit)
                respond(content = "", status = HttpStatusCode.NoContent)
            } else {
                refreshStarted.complete(Unit)
                releaseRefresh.await()
                respond(
                    content = """{"success":true,"data":{"accessToken":"updated","refreshToken":"rotated"}}""",
                    headers = JsonHeaders,
                )
            }
        }.use { client ->
            val refresh = async { sessionManager.refresh(httpClient = client, oldRefreshToken = session.refreshToken) }
            refreshStarted.await()
            sessionManager.signOut(client)
            logoutSent.await()
            releaseRefresh.complete(Unit)
            assertNull(refresh.await())
            assertEquals(UserSession(), sessionManager.current())
        }
    }

    private fun client(handler: MockRequestHandler): HttpClient = HttpClient(MockEngine(handler)) {
        defaultRequest {
            url("https://example.test/api/v1/")
            contentType(ContentType.Application.Json)
        }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        HttpResponseValidator { validateResponse { it.throwOnError() } }
    }
}

private val JsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
