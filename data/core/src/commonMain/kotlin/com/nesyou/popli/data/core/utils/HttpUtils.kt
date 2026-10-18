package com.nesyou.popli.data.core.utils

import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.core.responses.ErrorResponse
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess

//
// Created by Youness Lagmah on 9/14/26.
//

suspend fun HttpResponse.throwOnError(): Boolean {
    if (status.isSuccess())
        return true

    val responseError = body<ErrorResponse>()

    throw ApiException(message = responseError.message)
}
