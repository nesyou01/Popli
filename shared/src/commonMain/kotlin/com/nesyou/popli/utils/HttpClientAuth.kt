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
    install(Auth) {
        bearer {
            loadTokens {
                loadToken()?.let { token ->
                    BearerTokens(accessToken = token, refreshToken = null)
                }
            }

            sendWithoutRequest { request ->
                request.url.protocol == apiUrl.protocol &&
                        request.url.host == apiUrl.host &&
                        request.url.port == apiUrl.port &&
                        request.url.encodedPath.startsWith(apiUrl.encodedPath) &&
                        request.url.encodedPath !in setOf(
                    "${apiUrl.encodedPath}auth/login",
                    "${apiUrl.encodedPath}auth/register",
                )
            }
        }
    }
}
