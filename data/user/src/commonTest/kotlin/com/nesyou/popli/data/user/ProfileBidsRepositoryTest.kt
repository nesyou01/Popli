package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.EditProfileRepositoryImpl
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import com.nesyou.popli.domain.user.models.BidsFilter
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileBidsRepositoryTest {
    @Test
    fun requestsBidsWithDefaultStatusAndMapsListing() = runBlocking {
        val client = HttpClient(MockEngine { request ->
            assertEquals("/api/v1/profile/bids", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["per_page"])
            assertEquals("all", request.url.parameters["status"])
            respond("""{"success":true,"message":"Bids retrieved successfully.","data":$bidsPage}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) {
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        try {
            val result = repository(client).getBids()
            assertEquals(51L, result.page.data.single().id)
            val listing = result.page.data.single()
            assertEquals(21L, listing.productId)
            assertEquals("Air Jordan 4", listing.title)
            assertNull(listing.imageUrl)
            assertEquals(185001L, listing.currentBidMinor)
            assertEquals(180001L, listing.myBidMinor)
            assertEquals("outbid", listing.bidStatus)
            assertEquals("active", listing.status)
            assertEquals("MAD", listing.currency)
            assertEquals(12L, listing.bidCount)
            assertEquals(30L, listing.viewCount)
            assertEquals(4L, listing.favoriteCount)
            assertFalse(listing.isFavorited)
            assertNull(listing.startsAt)
            assertEquals("2026-11-08T12:00:00Z", listing.endsAt)
            assertEquals(9L, listing.seller.id)
            assertEquals("Seller", listing.seller.name)
            assertNull(listing.seller.username)
            assertNull(listing.seller.avatarUrl)
            assertEquals(1, result.page.currentPage)
            assertEquals(2, result.page.lastPage)
            assertEquals(20, result.page.perPage)
            assertEquals(24L, result.page.total)
            assertTrue(result.page.hasNextPage)
            assertEquals(30L, result.counts.all)
            assertEquals(24L, result.counts.active)
            assertEquals(6L, result.counts.ended)
        } finally { client.close() }
    }

    @Test
    fun sendsEachStatusAndPaginationWithoutLosingAggregateCounts() = runBlocking {
        for ((filter, wireValue) in listOf(
            BidsFilter.All to "all",
            BidsFilter.Active to "active",
            BidsFilter.Ended to "ended",
        )) {
            val client = testClient(MockEngine { request ->
                assertEquals(wireValue, request.url.parameters["status"])
                assertEquals("2", request.url.parameters["page"])
                assertEquals("50", request.url.parameters["per_page"])
                respond(
                    """{"success":true,"message":"Bids retrieved successfully.","data":${bidsPage.replace("\"current_page\": 1", "\"current_page\": 2")}}""",
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            })
            try {
                val result = repository(client).getBids(page = 2, perPage = 50, filter = filter)
                assertEquals(2, result.page.currentPage)
                assertFalse(result.page.hasNextPage)
                assertEquals(30L, result.counts.all)
                assertEquals(24L, result.page.total)
            } finally { client.close() }
        }
    }

    @Test
    fun rejectsInvalidPaginationBeforeSendingARequest() = runBlocking {
        val client = testClient(MockEngine { error("Invalid pagination must not reach the server") })
        try {
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 51)) {
                assertFailsWith<IllegalArgumentException> {
                    repository(client).getBids(page = page, perPage = perPage)
                }
            }
        } finally { client.close() }
    }

    @Test
    fun mapsEmptyBidsWithZeroCounts() = runBlocking {
        val body = """{
            "data": [],
            "meta": {"current_page": 1, "last_page": 1, "per_page": 20, "total": 0,
                "counts": {"all": 0, "active": 0, "ended": 0}}
        }"""
        val client = testClient(MockEngine {
            respond("""{"success":true,"message":"Bids retrieved successfully.","data":$body}""", headers = headersOf(HttpHeaders.ContentType, "application/json"))
        })
        try {
            val result = repository(client).getBids()
            assertTrue(result.page.data.isEmpty())
            assertFalse(result.page.hasNextPage)
            assertEquals(0L, result.page.total)
            assertEquals(0L, result.counts.all)
            assertEquals(0L, result.counts.active)
            assertEquals(0L, result.counts.ended)
        } finally { client.close() }
    }

    @Test
    fun propagatesAuthenticationAndValidationFailures() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.UnprocessableEntity)) {
            val client = testClient(MockEngine {
                respond(
                    """{"message":"Request rejected"}""",
                    status = status,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            })
            try {
                val failure = assertFailsWith<ClientRequestException> { repository(client).getBids() }
                assertEquals(status, failure.response.status)
            } finally { client.close() }
        }
    }
}

private fun testClient(engine: MockEngine) = HttpClient(engine) {
    expectSuccess = true
    defaultRequest { url("https://example.test/api/v1/") }
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
}

private fun repository(client: HttpClient) = ProfileRepositoryImpl(
    httpClient = client,
    appDispatchers = AppDispatchers(),
    editProfileRepository = EditProfileRepositoryImpl(
        httpClient = client,
        appDispatchers = AppDispatchers(),
        userSessionDataSource = object : DataStore<UserSession> {
            override val data = flowOf(UserSession())
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                error("Bids must not update the user session")
        },
    ),
)

private val bidsPage = """
{
  "data": [{
    "id": 51, "product_id": 21, "title": "Air Jordan 4", "image_url": null,
    "current_bid_minor": 185001, "currency": "MAD", "status": "active",
    "starts_at": null, "ends_at": "2026-11-08T12:00:00Z", "view_count": 30,
    "favorite_count": 4, "bid_count": 12, "is_favorited": false,
    "my_bid_minor": 180001, "bid_status": "outbid",
    "seller": {"id": 9, "name": "Seller", "username": null, "avatar_url": null}
  }],
  "links": {"first": null, "last": null, "prev": null, "next": null},
  "meta": {
    "current_page": 1, "from": 1, "last_page": 2, "per_page": 20, "total": 24,
    "links": [], "path": "https://example.test/api/v1/profile/bids", "to": 1,
    "counts": {"all": 30, "active": 24, "ended": 6}
  }
}
""".trimIndent()
