package com.nesyou.popli.data.home.sources

import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import me.tatarka.inject.annotations.Inject

@Inject
class CategoryDataSource(
    private val httpClient: HttpClient,
) {
    suspend fun getPage(page: Int, perPage: Int = 8): Page<Category> =
        httpClient.getApiData(
            urlString = "categories",
            page = page,
            perPage = perPage,
            transform = CategoryResponse::toDomain,
        )

    suspend fun getAll(): List<Category> = buildList {
        var page = 1
        do {
            val response = getPage(page = page)
            addAll(response.data)
            page = response.currentPage + 1
        } while (response.hasNextPage)
    }
}
