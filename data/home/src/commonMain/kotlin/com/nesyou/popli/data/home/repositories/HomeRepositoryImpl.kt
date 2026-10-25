package com.nesyou.popli.data.home.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.AuctionCardResponse
import com.nesyou.popli.data.home.responses.HomeResponse
import com.nesyou.popli.data.home.sources.CategoryDataSource
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class HomeRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
    private val categoryDataSource: CategoryDataSource,
) : HomeRepository {

    override suspend fun getCategories(): ImmutableList<Category> =
        withContext(appDispatchers.io) {
            ImmutableList(categoryDataSource.getAll().map { it.toDomain() })
        }

    override suspend fun getAuctions(
        feed: AuctionFeed,
        categoryId: Long?,
        filters: AuctionFilters,
        page: Int,
        perPage: Int,
    ): Page<Auction> =
        withContext(appDispatchers.io) {
            val response = httpClient.get("home/auctions") {
                authDataSource.addAuthorization(this)

                parameter(key = "feed", value = feed.value)
                if (categoryId != null)
                    parameter(key = "category_id", value = categoryId)
                filters.search?.let { parameter(key = "search", value = it) }
                filters.minimumPriceMinor?.let { parameter(key = "min_price_minor", value = it) }
                filters.maximumPriceMinor?.let { parameter(key = "max_price_minor", value = it) }
                filters.condition?.let { parameter(key = "condition", value = it.value) }
                filters.endingInMinutes?.let { parameter(key = "ending_in_minutes", value = it) }
                filters.sort?.let { parameter(key = "sort", value = it.value) }
                parameter(key = "page", value = page)
                parameter(key = "per_page", value = perPage)
            }.body<PageResponse<AuctionCardResponse>>()

            response.toDomain(AuctionCardResponse::toDomain)
        }

    override suspend fun getHome(categoryId: Long?): Home =
        withContext(appDispatchers.io) {
            val body = httpClient.get("home") {
                authDataSource.addAuthorization(this)

                if (categoryId != null)
                    parameter(key = "category_id", value = categoryId)
            }.body<Api<HomeResponse>>()

            (body.data ?: error("Missing home data")).toDomain()
        }
}
