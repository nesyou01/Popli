package com.nesyou.popli.utils

import com.nesyou.popli.data.core.constants.NetworkConstants.BASE_API_URL
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HttpClientAuthTest {
    @Test
    fun usesCurrentSessionAfterLoginAccountChangeAndLogout() = runBlocking {
        var token: String? = null
        val engine = MockEngine { respond(content = "OK") }
        val client = HttpClient(engine) {
            installApiAuth { token }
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
            installApiAuth { "session-token" }
        }
        try {
            val apiUrl = Url(BASE_API_URL)
            val urls = listOf(
                "${BASE_API_URL}auth/login",
                "${BASE_API_URL}auth/register",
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
}
