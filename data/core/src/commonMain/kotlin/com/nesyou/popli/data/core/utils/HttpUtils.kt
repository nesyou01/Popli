package com.nesyou.popli.data.core.utils

import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.ErrorResponse
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

//
// Created by Youness Lagmah on 9/14/26.
//

suspend fun HttpResponse.throwOnError(): Boolean {
    if (status.isSuccess())
        return true

    val error = try {
        body<ErrorResponse>().error
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        if (status != HttpStatusCode.Unauthorized) throw exception
        throw ApiException(message = status.description, statusCode = status.value)
    }

    throw ApiException(message = error.message, details = error.details, statusCode = status.value)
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

suspend inline fun <reified T, R> HttpClient.getApiData(
    urlString: String,
    page: Int,
    perPage: Int,
    noinline transform: (T) -> R,
    block: HttpRequestBuilder.() -> Unit = {},
): Page<R> = getBody<Api<List<T>>>(urlString) {
    parameter(key = "page", value = page)
    parameter(key = "perPage", value = perPage)
    block()
}.toDomain(transform)
