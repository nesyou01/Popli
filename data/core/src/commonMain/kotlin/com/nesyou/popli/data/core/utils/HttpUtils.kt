package com.nesyou.popli.data.core.utils

import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.ErrorResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess

//
// Created by Youness Lagmah on 9/14/26.
//

suspend fun HttpResponse.throwOnError(): Boolean {
    if (status.isSuccess())
        return true

    val error = body<ErrorResponse>().error

    throw ApiException(message = error.message, details = error.details)
}


suspend inline fun <reified T> HttpClient.getBody(
    urlString: String,
    page: Int? = null,
    perPage: Int = 20,
    block: HttpRequestBuilder.() -> Unit = {}
): T =
    get(urlString) {
        if (page != null)
            pagination(page, perPage)

        block()
    }.body<T>()


fun HttpRequestBuilder.pagination(page: Int, perPage: Int) {
    require(page >= 1 && perPage in 1..30)
    parameter(key = "page", value = page)
    parameter(key = "per_page", value = perPage)
}

suspend inline fun <reified T> HttpClient.getApiData(
    urlString: String,
    page: Int? = null,
    perPage: Int = 20,
    block: HttpRequestBuilder.() -> Unit = {}
): T = requireNotNull(getBody<Api<T>>(urlString, page, perPage, block).data)
