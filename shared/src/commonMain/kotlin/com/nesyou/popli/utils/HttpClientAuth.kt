package com.nesyou.popli.utils

import com.nesyou.popli.data.core.constants.NetworkConstants.BASE_API_URL
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.http.Url
import io.ktor.http.encodedPath

internal fun HttpClientConfig<*>.installApiAuth(loadToken: suspend () -> String?) {
    val apiUrl = Url(BASE_API_URL)
    val publicAuthPaths = setOf(
        "${apiUrl.encodedPath}auth/login",
        "${apiUrl.encodedPath}auth/register",
    )

    install(Auth) {
        bearer {
            loadTokens {
                loadToken()?.takeIf { it.isNotBlank() }?.let { token ->
                    BearerTokens(accessToken = token, refreshToken = null)
                }
            }

            sendWithoutRequest { request ->
                val url = request.url
                url.protocol == apiUrl.protocol &&
                        url.host == apiUrl.host &&
                        url.port == apiUrl.port &&
                        url.encodedPath.startsWith(apiUrl.encodedPath) &&
                        url.encodedPath !in publicAuthPaths
            }
        }
    }
}
