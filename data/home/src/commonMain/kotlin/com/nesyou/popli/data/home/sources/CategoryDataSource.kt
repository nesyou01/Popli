package com.nesyou.popli.data.home.sources

import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.home.responses.CategoryResponse
import io.ktor.client.HttpClient
import me.tatarka.inject.annotations.Inject

@Inject
class CategoryDataSource(
    private val httpClient: HttpClient,
) {
    suspend fun getPage(page: Int, perPage: Int = 8): PageResponse<CategoryResponse> =
        httpClient.getApiData(
            urlString = "categories",
            page = page,
            perPage = perPage,
        )

    suspend fun getAll(): List<CategoryResponse> = buildList {
        var page = 1
        do {
            val response = getPage(page = page)
            addAll(response.data)
            page = response.meta.currentPage + 1
        } while (page <= response.meta.lastPage)
    }
}
