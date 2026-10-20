package com.nesyou.popli.data.user.datasources

import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.user.local.UserSessionDataSource
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import kotlinx.coroutines.flow.firstOrNull
import me.tatarka.inject.annotations.Inject

@Inject
class AuthDataSourceImpl(
    private val userSessionDataSource: UserSessionDataSource
) : AuthDataSource {
    private var token: String? = null

    private suspend fun getStoredToken(): String? {
        token = userSessionDataSource.data.firstOrNull()?.token
        return token
    }


    override fun clean() {
        token = null
    }

    override suspend fun addAuthorization(builder: HttpRequestBuilder, accessToken: String?) {
        val token = accessToken ?: token ?: getStoredToken() ?: return

        builder.bearerAuth(token)
    }

}