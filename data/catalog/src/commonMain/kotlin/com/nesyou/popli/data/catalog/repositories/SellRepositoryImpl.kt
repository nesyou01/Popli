package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.requests.toMultipart
import com.nesyou.popli.data.catalog.responses.CreateListingResultResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.repositories.SellRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.contentType
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class SellRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
) : SellRepository {
    override suspend fun createListing(listing: CreateListing): CreatedListing =
        withContext(appDispatchers.io) {
            val multipart = listing.toMultipart()
            val response = httpClient.post("listings") {
                contentType(multipart.contentType)
                setBody(multipart)
            }.body<Api<CreateListingResultResponse>>()
            check(response.success) { response.message }
            requireNotNull(response.data) { "Missing created listing data" }.listing.toDomain()
        }
}
