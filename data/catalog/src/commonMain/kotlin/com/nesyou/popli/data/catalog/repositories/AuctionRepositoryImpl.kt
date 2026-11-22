package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.responses.AuctionResultResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.utils.getBody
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
) : AuctionRepository {

    override suspend fun getAuction(auctionId: String): AuctionDetails =
        withContext(appDispatchers.io) {
            val response = httpClient.getBody<Api<AuctionResultResponse>>("auctions/$auctionId")
            requireNotNull(response.data).auction.toDomain()
        }

    override suspend fun setFavorite(auctionId: String, isFavorite: Boolean) =
        withContext(appDispatchers.io) {
            emptyRequest(
                path = "listings/$auctionId/favorite",
                method = if (isFavorite) HttpMethod.Put else HttpMethod.Delete,
            )
        }

    override suspend fun recordView(auctionId: String) = withContext(appDispatchers.io) {
        emptyRequest(path = "listings/$auctionId/views", method = HttpMethod.Post)
    }

    private suspend fun emptyRequest(
        path: String,
        method: HttpMethod,
        block: HttpRequestBuilder.() -> Unit = {},
    ) {
        httpClient.request(path) {
            this.method = method

            block()
        }.body<Api<Unit>>()
    }
}
