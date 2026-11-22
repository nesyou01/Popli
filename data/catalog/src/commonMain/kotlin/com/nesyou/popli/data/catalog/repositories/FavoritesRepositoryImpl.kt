package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.responses.FavoritesResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.models.FavoritesPage
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.http.HttpMethod
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class FavoritesRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
) : FavoritesRepository {

    override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage =
        withContext(appDispatchers.io) {
            require(page >= 1)
            require(perPage in 1..50)
            httpClient.getApiData<FavoritesResponse>("profile/favorites") {
                parameter(key = "page", value = page)
                parameter(key = "per_page", value = perPage)
                parameter(key = "type", value = filter.value)
            }.toDomain()
        }

    override suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean) =
        withContext(appDispatchers.io) {
            setFavorite(path = "listings/$auctionId/favorite", isFavorite = isFavorite)
        }

    override suspend fun setProductFavorite(productId: String, isFavorite: Boolean) =
        withContext(appDispatchers.io) {
            setFavorite(path = "products/$productId/favorite", isFavorite = isFavorite)
        }

    private suspend fun setFavorite(path: String, isFavorite: Boolean) {
        httpClient.request(path) {
            method = if (isFavorite) HttpMethod.Put else HttpMethod.Delete
        }.body<Api<Unit>>()
    }
}
