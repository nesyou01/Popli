package com.nesyou.popli.data.home.sources

import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.home.responses.CategoryResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import me.tatarka.inject.annotations.Inject

@Inject
class CategoryDataSource(
    private val httpClient: HttpClient,
    private val authDataSource: AuthDataSource,
) {
    suspend fun getPage(page: Int): PageResponse<CategoryResponse> =
        httpClient.get("categories") {
            authDataSource.addAuthorization(this)
            parameter(key = "page", value = page)
            parameter(key = "per_page", value = 8)
        }.body()

    suspend fun getAll(): List<CategoryResponse> = buildList {
        var page = 1
        do {
            val response = getPage(page = page)
            addAll(response.data)
            page = response.meta.currentPage + 1
        } while (page <= response.meta.lastPage)
    }
}
