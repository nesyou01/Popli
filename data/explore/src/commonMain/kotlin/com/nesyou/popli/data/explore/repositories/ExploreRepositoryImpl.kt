package com.nesyou.popli.data.explore.repositories

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.core.utils.getBody
import com.nesyou.popli.data.explore.mappers.toDomain
import com.nesyou.popli.data.explore.responses.ExploreResponse
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.SellerResponse
import com.nesyou.popli.data.home.sources.CategoryDataSource
import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.explore.repositories.ExploreRepository
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class ExploreRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val categoryDataSource: CategoryDataSource,
) : ExploreRepository {

    override suspend fun getExplore(categoryId: Long?, page: Int): Explore =
        withContext(appDispatchers.io) {
            val body = getResponse<Api<ExploreResponse>>(
                path = "explore",
                categoryId = categoryId,
                page = page,
            )

            body.data?.toDomain(categories = categoryDataSource.getAll()) ?: error("Missing explore data")
        }

    override suspend fun getCategories(categoryId: Long?, page: Int): Page<Category> =
        withContext(appDispatchers.io) {
            categoryDataSource.getPage(page = page).toDomain { it.toDomain() }
        }

    override suspend fun getNewArrivals(categoryId: Long?, page: Int): Page<Auction> =
        withContext(appDispatchers.io) {
            val body = getResponse<Api<PageResponse<AuctionSummaryResponse>>>(
                path = "explore/new-arrivals",
                categoryId = categoryId,
                page = page,
            )

            requireNotNull(body.data).toDomain(AuctionSummaryResponse::toDomain)
        }

    override suspend fun getTopSellers(categoryId: Long?, page: Int): Page<Seller> =
        withContext(appDispatchers.io) {
            val body = getResponse<Api<PageResponse<SellerResponse>>>(
                path = "explore/top-sellers",
                categoryId = categoryId,
                page = page,
            )

            requireNotNull(body.data).toDomain(SellerResponse::toDomain)
        }

    private suspend inline fun <reified T> getResponse(
        path: String,
        categoryId: Long?,
        page: Int,
    ): T = httpClient.getBody(urlString = path, page = page) {
        if (categoryId != null)
            parameter(key = "category_id", value = categoryId)
    }
}
