package com.nesyou.popli.data.catalog

import com.nesyou.popli.data.catalog.repositories.OrdersRepositoryImpl
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.domain.orders.models.OrdersFilter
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
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OrdersRepositoryTest {
    @Test
    fun requestsMineAndMapsNestedProductStringIdsAndAggregateCounts() = runBlocking {
        val client = client(MockEngine { request ->
            assertEquals("/api/v1/orders/mine", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("all", request.url.parameters["status"])
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["perPage"])
            assertNull(request.url.parameters["per_page"])
            respond(pageJson(), headers = jsonHeaders)
        })
        try {
            val result = repository(client).getOrders()
            val order = result.page.data.single()
            assertEquals("01ORDER", order.id)
            assertEquals("01PRODUCT", order.product.id)
            assertEquals("Air Jordan 4", order.product.title)
            assertEquals("shoe.jpg", order.product.imageUrl)
            assertEquals(2, order.quantity)
            assertEquals(185001L, order.amountMinor)
            assertEquals("MAD", order.currency)
            assertEquals("shipped", order.status)
            assertEquals("2026-11-09", order.estimatedDelivery?.from)
            assertEquals("2026-11-11", order.estimatedDelivery?.to)
            assertNull(order.deliveredAt)
            assertEquals("01SELLER", order.seller.id)
            assertEquals("Seller", order.seller.name)
            assertEquals("seller", order.seller.username)
            assertEquals("avatar.jpg", order.seller.avatarUrl)
            assertFalse(order.hasReview)
            assertEquals(1, result.page.currentPage)
            assertEquals(2, result.page.lastPage)
            assertEquals(20, result.page.perPage)
            assertEquals(24L, result.page.total)
            assertTrue(result.page.hasNextPage)
            assertEquals(30L, result.counts.all)
            assertEquals(24L, result.counts.active)
            assertEquals(6L, result.counts.completed)
        } finally { client.close() }
    }

    @Test
    fun sendsEachFilterAndSupportsOneHundredItemsPerPage() = runBlocking {
        for (filter in OrdersFilter.entries) {
            val client = client(MockEngine { request ->
                assertEquals(filter.value, request.url.parameters["status"])
                assertEquals("2", request.url.parameters["page"])
                assertEquals("100", request.url.parameters["perPage"])
                respond(pageJson(page = 2, perPage = 100, total = 101), headers = jsonHeaders)
            })
            try {
                val result = repository(client).getOrders(page = 2, perPage = 100, filter = filter)
                assertEquals(2, result.page.currentPage)
                assertEquals(2, result.page.lastPage)
                assertFalse(result.page.hasNextPage)
                assertEquals(30L, result.counts.all)
            } finally { client.close() }
        }
    }

    @Test
    fun preservesNullableAmountsDeliveryAndSellerFields() = runBlocking {
        val order = orderJson
            .replace("185001", "null")
            .replace("\"MAD\"", "null")
            .replace("\"shoe.jpg\"", "null")
            .replace("{\"from\":\"2026-11-09\",\"to\":\"2026-11-11\"}", "null")
            .replace("\"Seller\"", "null")
            .replace("\"username\":\"seller\"", "\"username\":null")
            .replace("\"avatar.jpg\"", "null")
        val client = client(MockEngine { respond(pageJson(order = order), headers = jsonHeaders) })
        try {
            val result = repository(client).getOrders().page.data.single()
            assertNull(result.amountMinor)
            assertNull(result.currency)
            assertNull(result.product.imageUrl)
            assertNull(result.estimatedDelivery)
            assertNull(result.deliveredAt)
            assertNull(result.seller.name)
            assertNull(result.seller.username)
            assertNull(result.seller.avatarUrl)
        } finally { client.close() }
    }

    @Test
    fun mapsCompletedOrderReviewAndDeliveryTimestamp() = runBlocking {
        val order = orderJson.replace("\"shipped\"", "\"completed\"")
            .replace("\"hasReview\":false", "\"hasReview\":true")
            .replace("\"deliveredAt\":null", "\"deliveredAt\":\"2026-11-07T12:00:00Z\"")
        val client = client(MockEngine { respond(pageJson(order = order), headers = jsonHeaders) })
        try {
            val result = repository(client).getOrders(filter = OrdersFilter.Completed).page.data.single()
            assertEquals("completed", result.status)
            assertTrue(result.hasReview)
            assertEquals("2026-11-07T12:00:00Z", result.deliveredAt)
        } finally { client.close() }
    }

    @Test
    fun emptyPageHasNoNextPageAndPreservesCounts() = runBlocking {
        val client = client(MockEngine { respond(pageJson(order = "", total = 0), headers = jsonHeaders) })
        try {
            val result = repository(client).getOrders()
            assertTrue(result.page.data.isEmpty())
            assertFalse(result.page.hasNextPage)
            assertEquals(0L, result.page.total)
            assertEquals(30L, result.counts.all)
        } finally { client.close() }
    }

    @Test
    fun requiresAllNamedCounts() = runBlocking {
        val client = client(MockEngine {
            respond(pageJson().replace("\"completed\":6", "\"other\":6"), headers = jsonHeaders)
        })
        try {
            assertFailsWith<JsonConvertException> { repository(client).getOrders() }
            Unit
        } finally { client.close() }
    }

    @Test
    fun rejectsInvalidPaginationBeforeNetworkAccess() = runBlocking {
        val client = client(MockEngine { error("Invalid pagination reached network") })
        try {
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 101)) {
                assertFailsWith<IllegalArgumentException> {
                    repository(client).getOrders(page = page, perPage = perPage)
                }
            }
        } finally { client.close() }
    }

    @Test
    fun propagatesAuthenticationAndValidationErrors() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.BadRequest)) {
            val client = client(MockEngine { respond("{}", status = status, headers = jsonHeaders) })
            try {
                val error = assertFailsWith<ClientRequestException> { repository(client).getOrders() }
                assertEquals(status, error.response.status)
            } finally { client.close() }
        }
    }
}

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
private fun client(engine: MockEngine) = HttpClient(engine) {
    expectSuccess = true
    defaultRequest { url("https://example.test/api/v1/") }
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
}
private fun repository(client: HttpClient) = OrdersRepositoryImpl(
    httpClient = client,
    appDispatchers = AppDispatchers(),
)
private fun pageJson(order: String = orderJson, page: Int = 1, perPage: Int = 20, total: Long = 24) =
    """{"success":true,"data":[$order],"meta":{"page":$page,"perPage":$perPage,"total":$total,
        "counts":{"all":30,"active":24,"completed":6}}}"""

private val orderJson = """{
    "id":"01ORDER","status":"shipped","amountMinor":185001,"currency":"MAD","quantity":2,
    "estimatedDelivery":{"from":"2026-11-09","to":"2026-11-11"},"deliveredAt":null,
    "product":{"id":"01PRODUCT","title":"Air Jordan 4","imageUrl":"shoe.jpg"},
    "seller":{"id":"01SELLER","name":"Seller","username":"seller","avatarUrl":"avatar.jpg"},
    "hasReview":false
}"""
