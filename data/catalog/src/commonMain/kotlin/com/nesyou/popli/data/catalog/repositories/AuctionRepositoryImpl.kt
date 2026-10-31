package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.responses.AuctionResultResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.request
import io.ktor.http.HttpMethod
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class AuctionRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
) : AuctionRepository {

    override suspend fun getAuction(auctionId: Long): AuctionDetails =
        withContext(appDispatchers.io) {
            api<AuctionResultResponse>(
                path = "auctions/$auctionId",
                method = HttpMethod.Get,
            ).auction.toDomain()
        }

    override suspend fun setFavorite(auctionId: Long, isFavorite: Boolean) =
        withContext(appDispatchers.io) {
            emptyRequest(
                path = "listings/$auctionId/favorite",
                method = if (isFavorite) HttpMethod.Put else HttpMethod.Delete,
            )
        }

    override suspend fun recordView(auctionId: Long) = withContext(appDispatchers.io) {
        emptyRequest(path = "listings/$auctionId/views", method = HttpMethod.Post)
    }

    private suspend inline fun <reified T> api(
        path: String,
        method: HttpMethod,
        block: HttpRequestBuilder.() -> Unit = {},
    ): T {
        val response = httpClient.request(path) {
            this.method = method
            authDataSource.addAuthorization(this)
            block()
        }.body<Api<T>>()
        return requireNotNull(response.data)
    }

    private suspend fun emptyRequest(
        path: String,
        method: HttpMethod,
        block: HttpRequestBuilder.() -> Unit = {},
    ) {
        httpClient.request(path) {
            this.method = method
            authDataSource.addAuthorization(this)
            block()
        }.body<Api<Unit>>()
    }
}
