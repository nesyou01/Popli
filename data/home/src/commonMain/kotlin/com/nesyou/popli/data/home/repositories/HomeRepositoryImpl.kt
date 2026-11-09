package com.nesyou.popli.data.home.repositories

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.core.utils.getBody
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import com.nesyou.popli.data.home.responses.HomeResponse
import com.nesyou.popli.data.home.sources.CategoryDataSource
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class HomeRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val categoryDataSource: CategoryDataSource,
) : HomeRepository {

    override suspend fun getCategories(): ImmutableList<Category> =
        withContext(appDispatchers.io) {
            ImmutableList(categoryDataSource.getAll().map { it.toDomain() })
        }

    override suspend fun getCategories(page: Int, perPage: Int): Page<Category> =
        withContext(appDispatchers.io) {
            categoryDataSource.getPage(page = page, perPage = perPage).toDomain { it.toDomain() }
        }

    override suspend fun getAuctions(
        feed: AuctionFeed,
        categoryId: Long?,
        filters: AuctionFilters,
        page: Int,
        perPage: Int,
    ): Page<Auction> =
        withContext(appDispatchers.io) {
            val response = httpClient.getApiData<PageResponse<AuctionSummaryResponse>>(
                urlString = "home/auctions",
                page = page,
                perPage = perPage,
            ) {
                parameter(key = "feed", value = feed.value)
                if (categoryId != null)
                    parameter(key = "category_id", value = categoryId)
                filters.search?.let { parameter(key = "search", value = it) }
                filters.minimumPriceMinor?.let { parameter(key = "min_price_minor", value = it) }
                filters.maximumPriceMinor?.let { parameter(key = "max_price_minor", value = it) }
                filters.condition?.let { parameter(key = "condition", value = it.value) }
                filters.endingInMinutes?.let { parameter(key = "ending_in_minutes", value = it) }
                filters.sort?.let { parameter(key = "sort", value = it.value) }
            }

            response.toDomain(AuctionSummaryResponse::toDomain)
        }

    override suspend fun getHomeFeed(page: Int, perPage: Int): Page<HomeFeedItem> =
        withContext(appDispatchers.io) {
            val response = httpClient.getApiData<PageResponse<HomeFeedCardResponse>>(
                urlString = "home/feed",
                page = page,
                perPage = perPage,
            )
            response.toDomain { it.toDomain() }
        }

    override suspend fun getHome(categoryId: Long?): Home =
        withContext(appDispatchers.io) {
            val body = httpClient.getBody<Api<HomeResponse>>("home") {
                if (categoryId != null)
                    parameter(key = "category_id", value = categoryId)
            }

            (body.data ?: error("Missing home data")).toDomain()
        }
}
