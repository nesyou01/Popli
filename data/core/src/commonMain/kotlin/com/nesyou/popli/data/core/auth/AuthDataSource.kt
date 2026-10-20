package com.nesyou.popli.data.core.auth

import io.ktor.client.request.HttpRequestBuilder

interface AuthDataSource {

    suspend fun addAuthorization(builder: HttpRequestBuilder, accessToken: String? = null)

    fun clean()
}
