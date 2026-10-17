package com.nesyou.popli.data.user.repositories.impl


import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.utils.throwOnError
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.repositories.AuthRepository
import com.nesyou.popli.data.user.requests.LoginRequest
import com.nesyou.popli.data.user.requests.RegisterRequest
import com.nesyou.popli.data.user.responses.AuthResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

//
// Created by Youness Lagmah on 9/11/26.
//

@Inject
class AuthRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val userSessionDataSource: UserSessionDataSource,
) : AuthRepository {


    override suspend fun register(
        email: String,
        name: String,
        password: String,
        passwordConfirmation: String
    ): Boolean = withContext(appDispatchers.io) {
        val request = RegisterRequest(
            email = email,
            name = name,
            password = password,
            passwordConfirmation = passwordConfirmation
        )

        httpClient.post("auth/register") {
            setBody(request)
        }.handleAuth()
    }

    override suspend fun login(id: String, password: String): Boolean =
        withContext(appDispatchers.io) {
            val request = LoginRequest(email = id, password = password)

            httpClient.post("auth/login") {
                setBody(request)
            }.handleAuth()
        }


    override suspend fun logout() {
        withContext(appDispatchers.io) {
//            authDataSource.clean()
//            userSessionDataSource.updateData {
//                it.copy(
//                    token = null,
//                    user = null,
//                    isTutorialPlayed = false
//                )
//            }
        }
    }


//    override suspend fun refresh(token: String?) {
//        withContext(appDispatchers.io) {
//            val response = httpClient.get("users/me") {
//                authDataSource.addAuthorization(this, token)
//            }.body<User>()
//
//            userSessionDataSource.updateData {
//                it.copy(
//                    user = response
//                )
//            }
//        }
//    }

    private suspend fun HttpResponse.handleAuth(): Boolean {
        throwOnError()

        val response = requireNotNull(body<Api<AuthResponse>>().data)

        userSessionDataSource.updateData {
            it.copy(
                token = response.token,
                user = response.user
            )
        }

        return true
    }


}
