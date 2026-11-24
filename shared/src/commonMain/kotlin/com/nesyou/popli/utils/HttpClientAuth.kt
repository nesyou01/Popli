package com.nesyou.popli.utils

import com.nesyou.popli.data.core.constants.NetworkConstants.BASE_API_URL
import com.nesyou.popli.data.user.local.models.UserSession
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.AuthCircuitBreaker
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url

internal fun HttpClientConfig<*>.installApiAuth(
    loadSession: suspend () -> UserSession,
    refresh: suspend (HttpClient, String?) -> String?,
) {
    val apiUrl = Url(BASE_API_URL)
    val apiPath = apiUrl.encodedPath
    val publicAuthRoutes = setOf("auth/login", "auth/register", "auth/refresh", "auth/logout")

    fun Url.needsAuth(): Boolean =
        protocol == apiUrl.protocol &&
                host == apiUrl.host &&
                port == apiUrl.port &&
                encodedPath.startsWith(apiPath) &&
                encodedPath.removePrefix(apiPath) !in publicAuthRoutes

    install(Auth) {
        bearer {
            sendWithoutRequest { request ->
                request.url.build().needsAuth() &&
                        !request.headers.contains(HttpHeaders.Authorization)
            }

            loadTokens {
                val session = loadSession()
                session.token?.takeIf { it.isNotBlank() }
                    ?.let { BearerTokens(it, session.refreshToken) }
            }

            refreshTokens {
                println("HTTP refreshTokens")

                val accessToken =
                    refresh(client, oldTokens?.refreshToken) ?: return@refreshTokens null

                println("HTTP refreshTokens accessToken")

                BearerTokens(accessToken, loadSession().refreshToken)
            }
        }

        reAuthorizeOnResponse { response ->
            val request = response.call.request
            if (response.status != HttpStatusCode.Unauthorized || !request.url.needsAuth()) {
                return@reAuthorizeOnResponse false
            }
            if (request.attributes.contains(AuthCircuitBreaker)) return@reAuthorizeOnResponse false

            val currentToken = loadSession().token?.takeIf { it.isNotBlank() }
                ?: return@reAuthorizeOnResponse false

            val re = request.headers[HttpHeaders.Authorization] == "Bearer $currentToken"

            println("HTTP reAuthorizeOnResponse ${re}")

            re
        }
    }
}
