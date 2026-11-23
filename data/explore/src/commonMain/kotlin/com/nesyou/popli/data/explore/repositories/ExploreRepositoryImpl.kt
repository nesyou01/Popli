package com.nesyou.popli.data.explore.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.explore.mappers.toDomain
import com.nesyou.popli.data.explore.responses.ExploreResponse
import com.nesyou.popli.data.explore.responses.ExploreSellerResponse
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import com.nesyou.popli.data.home.sources.CategoryDataSource
import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.explore.models.ExploreSeller
import com.nesyou.popli.domain.explore.repositories.ExploreRepository
import com.nesyou.popli.domain.home.models.HomeFeedItem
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

    override suspend fun getExplore(categoryId: String?): Explore =
        withContext(appDispatchers.io) {
            val response = httpClient.getApiData<ExploreResponse>(urlString = "explore") {
                if (categoryId != null) parameter(key = "categoryId", value = categoryId)
            }

            response.toDomain(categories = categoryDataSource.getAll())
        }

    override suspend fun getNewArrivals(
        categoryId: String?,
        page: Int,
        perPage: Int,
    ): Page<HomeFeedItem> = withContext(appDispatchers.io) {
        httpClient.getApiData<HomeFeedCardResponse, HomeFeedItem>(
            urlString = "explore/new-arrivals",
            page = page,
            perPage = perPage,
            transform = HomeFeedCardResponse::toDomain,
        ) {
            if (categoryId != null) parameter(key = "categoryId", value = categoryId)
        }
    }

    override suspend fun getTopSellers(
        categoryId: String?,
        page: Int,
        perPage: Int,
    ): Page<ExploreSeller> = withContext(appDispatchers.io) {
        httpClient.getApiData<ExploreSellerResponse, ExploreSeller>(
            urlString = "explore/top-sellers",
            page = page,
            perPage = perPage,
            transform = ExploreSellerResponse::toDomain,
        ) {
            if (categoryId != null) parameter(key = "categoryId", value = categoryId)
        }
    }
}
