package com.nesyou.popli.data.user.session

import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.requests.RefreshTokenRequest
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.responses.RefreshTokenResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

class AuthSessionManager(private val sessionDataSource: UserSessionDataSource) {
    private val refreshMutex = Mutex()
    val signedIn = sessionDataSource.data.map { !it.token.isNullOrBlank() }.distinctUntilChanged()

    suspend fun current(): UserSession = sessionDataSource.data.first()

    internal suspend fun signIn(
        accessToken: String,
        refreshToken: String,
        profile: ProfileResponse
    ) {
        require(accessToken.isNotBlank() && refreshToken.isNotBlank())

        sessionDataSource.updateData {
            UserSession(
                token = accessToken,
                refreshToken = refreshToken,
                profile = profile,
                sessionId = Uuid.random().toString(),
            )
        }
    }

    suspend fun refresh(httpClient: HttpClient, oldRefreshToken: String?): String? =
        refreshMutex.withLock {
            val storedSession = current()
            val refreshToken = storedSession.refreshToken ?: return null

            if (refreshToken != oldRefreshToken)
                return refreshToken

            val tokens = try {
                val response = httpClient.post("auth/refresh") {
                    setBody(RefreshTokenRequest(refreshToken))
                }
                if (response.status == HttpStatusCode.Unauthorized) {
                    updateCurrent { UserSession() }
                    return null
                }
                check(response.status == HttpStatusCode.OK) { "Unexpected refresh response status" }
                requireNotNull(response.body<Api<RefreshTokenResponse>>().data)
            } catch (error: ApiException) {
                if (error.statusCode != HttpStatusCode.Unauthorized.value) throw error
                updateCurrent { UserSession() }
                return null
            }

            require(tokens.accessToken.isNotBlank() && tokens.refreshToken.isNotBlank())
            val applied = updateCurrent {
                it.copy(
                    token = tokens.accessToken,
                    refreshToken = tokens.refreshToken,
                )
            }
            tokens.accessToken.takeIf { applied }
        }

    internal suspend fun signOut(httpClient: HttpClient) = withContext(NonCancellable) {
        val sessionToSignOut = current()
        sessionDataSource.updateData { session ->
            if (session.sessionId == sessionToSignOut.sessionId) UserSession() else session
        }
        val refreshToken = sessionToSignOut.refreshToken ?: return@withContext
        try {
            withTimeoutOrNull(5_000.milliseconds) {
                httpClient.post("auth/logout") {
                    setBody(RefreshTokenRequest(refreshToken))
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            // Local sign-out is already committed when the server is unreachable.
        }
        Unit
    }


    suspend fun updateProfile(profile: ProfileResponse) {
        sessionDataSource.updateData { session ->
            if (!session.token.isNullOrBlank()) {
                session.copy(profile = profile)
            } else {
                session
            }
        }
    }

    private suspend fun updateCurrent(
        updateSession: (UserSession) -> UserSession,
    ): Boolean {
        sessionDataSource.updateData { session ->
            updateSession(session)
        }
        return true
    }
}
