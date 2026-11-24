package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import com.nesyou.popli.data.user.session.AuthSessionManager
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
    fun requestsMineAndPreservesAuctionAndProductStringIds() = runBlocking {
        val client = testClient(MockEngine { request ->
            assertEquals("/api/v1/bids/mine", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["perPage"])
            assertNull(request.url.parameters["per_page"])
            assertEquals("all", request.url.parameters["status"])
            respond(pageJson(), headers = jsonHeaders)
        })
        try {
            val result = repository(client).getBids()
            val bid = result.page.data.single()
            assertEquals("01AUCTION", bid.auctionId)
            assertEquals("01PRODUCT", bid.productId)
            assertEquals("Air Jordan 4", bid.title)
            assertNull(bid.imageUrl)
            assertEquals(185001L, bid.currentBidMinor)
            assertEquals(180001L, bid.myBidMinor)
            assertEquals("outbid", bid.bidStatus)
            assertEquals("active", bid.auctionStatus)
            assertEquals("MAD", bid.currency)
            assertEquals(12L, bid.bidCount)
            assertFalse(bid.isFavorited)
            assertEquals("2026-11-01T12:00:00Z", bid.startsAt)
            assertEquals("2026-11-08T12:00:00Z", bid.endsAt)
            assertEquals("01SELLER", bid.seller.id)
            assertNull(bid.seller.name)
            assertEquals("seller", bid.seller.username)
            assertNull(bid.seller.avatarUrl)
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
    fun sendsEachFilterAndSupportsOneHundredItemsPerPage() = runBlocking {
        for (filter in BidsFilter.entries) {
            val client = testClient(MockEngine { request ->
                assertEquals(filter.value, request.url.parameters["status"])
                assertEquals("2", request.url.parameters["page"])
                assertEquals("100", request.url.parameters["perPage"])
                respond(pageJson(page = 2, perPage = 100, total = 101), headers = jsonHeaders)
            })
            try {
                val result = repository(client).getBids(page = 2, perPage = 100, filter = filter)
                assertEquals(2, result.page.currentPage)
                assertEquals(2, result.page.lastPage)
                assertFalse(result.page.hasNextPage)
                assertEquals(30L, result.counts.all)
            } finally { client.close() }
        }
    }

    @Test
    fun rejectsInvalidPaginationBeforeSendingARequest() = runBlocking {
        val client = testClient(MockEngine { error("Invalid pagination must not reach server") })
        try {
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 101)) {
                assertFailsWith<IllegalArgumentException> {
                    repository(client).getBids(page = page, perPage = perPage)
                }
            }
        } finally { client.close() }
    }

    @Test
    fun emptyPageHasNoNextPageAndPreservesCounts() = runBlocking {
        val client = testClient(MockEngine { respond(pageJson(bid = "", total = 0), headers = jsonHeaders) })
        try {
            val result = repository(client).getBids()
            assertTrue(result.page.data.isEmpty())
            assertFalse(result.page.hasNextPage)
            assertEquals(0L, result.page.total)
            assertEquals(30L, result.counts.all)
        } finally { client.close() }
    }

    @Test
    fun propagatesAuthenticationAndValidationFailures() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.BadRequest)) {
            val client = testClient(MockEngine { respond("{}", status = status, headers = jsonHeaders) })
            try {
                val error = assertFailsWith<ClientRequestException> { repository(client).getBids() }
                assertEquals(status, error.response.status)
            } finally { client.close() }
        }
    }
}

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
private fun testClient(engine: MockEngine) = HttpClient(engine) {
    expectSuccess = true
    defaultRequest { url("https://example.test/api/v1/") }
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
}
private fun repository(client: HttpClient): ProfileRepositoryImpl {
    val store = object : DataStore<UserSession> {
        override val data = flowOf(UserSession())
        override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
            error("Bids must not update the user session")
    }
    return ProfileRepositoryImpl(
        httpClient = client,
        appDispatchers = AppDispatchers(),
        userSessionDataSource = store,
        authSessionManager = AuthSessionManager(store),
    )
}

private fun pageJson(bid: String = bidJson, page: Int = 1, perPage: Int = 20, total: Long = 24) =
    """{"success":true,"data":[$bid],"meta":{"page":$page,"perPage":$perPage,"total":$total,
        "counts":{"all":30,"active":24,"ended":6}}}"""

private val bidJson = """{
    "auctionId":"01AUCTION","productId":"01PRODUCT","title":"Air Jordan 4","imageUrl":null,
    "currentBidMinor":185001,"currency":"MAD","auctionStatus":"active",
    "startsAt":"2026-11-01T12:00:00Z","endsAt":"2026-11-08T12:00:00Z","bidCount":12,
    "isFavorited":false,"myBidMinor":180001,"bidStatus":"outbid",
    "seller":{"id":"01SELLER","name":null,"username":"seller","avatarUrl":null}
}"""
