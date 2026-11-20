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
    refresh: suspend (HttpClient) -> String?,
) {
    val apiUrl = Url(BASE_API_URL)
    val publicAuthPaths = setOf("login", "register", "refresh", "logout")
        .mapTo(mutableSetOf()) { "${apiUrl.encodedPath}auth/$it" }

    fun Url.needsAuth(): Boolean =
        protocol == apiUrl.protocol &&
                host == apiUrl.host &&
                port == apiUrl.port &&
                encodedPath.startsWith(apiUrl.encodedPath) &&
                encodedPath !in publicAuthPaths

    fun UserSession.isSameLoginAs(other: UserSession): Boolean =
        if (sessionId == null) other.sessionId == null && token == other.token
        else sessionId == other.sessionId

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
                val session = response.call.request.attributes[requestSession]
                val accessToken = refresh(client, session) ?: return@refreshTokens null
                BearerTokens(accessToken, loadSession().refreshToken)
            }
        }

        reAuthorizeOnResponse { response ->
            val request = response.call.request
            if (response.status != HttpStatusCode.Unauthorized || !request.url.needsAuth()) {
                return@reAuthorizeOnResponse false
            }
            if (request.attributes.contains(AuthCircuitBreaker)) return@reAuthorizeOnResponse false
            val session =
                request.attributes.getOrNull(requestSession) ?: return@reAuthorizeOnResponse false
            request.headers[HttpHeaders.Authorization] == "Bearer ${session.token}" &&
                    session.isSameLoginAs(loadSession())
        }
    }
}
