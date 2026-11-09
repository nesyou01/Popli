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
    fun requestsOrdersAndMapsOrderDetailsAndAggregateCounts() = runBlocking {
        val client = client(MockEngine { request ->
            assertEquals("/api/v1/orders", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("all", request.url.parameters["status"])
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["per_page"])
            respond(pageJson(), headers = jsonHeaders)
        })
        try {
            val result = repository(client).getOrders()
            val order = result.page.data.single()
            assertEquals(81L, order.id)
            assertEquals("PO10482", order.orderNumber)
            assertEquals(51L, order.auctionId)
            assertEquals("Air Jordan 4", order.title)
            assertEquals("shoe.jpg", order.imageUrl)
            assertEquals(mapOf("size" to "EU 42", "colorway" to "Black / White"), order.attributes)
            assertEquals(1, order.quantity)
            assertEquals(185001L, order.amountMinor)
            assertEquals("MAD", order.currency)
            assertEquals("shipped", order.status)
            assertEquals("Shipped", order.statusLabel)
            assertEquals("2026-11-09", order.estimatedDelivery?.from)
            assertEquals("2026-11-11", order.estimatedDelivery?.to)
            assertNull(order.deliveredAt)
            assertEquals(7L, order.buyer.id)
            assertEquals("Buyer", order.buyer.name)
            assertNull(order.buyer.username)
            assertNull(order.buyer.avatarUrl)
            assertEquals(9L, order.seller.id)
            assertEquals("Seller", order.seller.name)
            assertEquals("seller", order.seller.username)
            assertEquals("avatar.jpg", order.seller.avatarUrl)
            assertFalse(order.hasReview)
            assertEquals("2026-11-05T12:00:00Z", order.createdAt)
            assertEquals("2026-11-05T13:00:00Z", order.paidAt)
            assertEquals("2026-11-06T12:00:00Z", order.shippedAt)
            assertNull(order.completedAt)
            assertEquals(1, result.page.currentPage)
            assertEquals(2, result.page.lastPage)
            assertEquals(20, result.page.perPage)
            assertEquals(4L, result.page.total)
            assertTrue(result.page.hasNextPage)
            assertEquals(9L, result.counts.all)
            assertEquals(4L, result.counts.active)
            assertEquals(5L, result.counts.completed)
        } finally { client.close() }
    }

    @Test
    fun decodesEmptyAttributesObjectFromLiveOrdersResponse() = runBlocking {
        val order = orderJson.replace(
            "\"attributes\":{\"size\":\"EU 42\",\"colorway\":\"Black / White\"}",
            "\"attributes\":{}",
        )
        val client = client(MockEngine { respond(pageJson(order = order), headers = jsonHeaders) })
        try {
            val result = repository(client).getOrders().page.data.single()
            assertEquals(emptyMap<String, String>(), result.attributes)
        } finally { client.close() }
    }

    @Test
    fun sendsEveryFilterAndMaximumPageSizeAndPreservesCounts() = runBlocking {
        for ((filter, value) in listOf(
            OrdersFilter.All to "all",
            OrdersFilter.Active to "active",
            OrdersFilter.Completed to "completed",
        )) {
            val client = client(MockEngine { request ->
                assertEquals(value, request.url.parameters["status"])
                assertEquals("2", request.url.parameters["page"])
                assertEquals("50", request.url.parameters["per_page"])
                respond(pageJson(currentPage = 2), headers = jsonHeaders)
            })
            try {
                val result = repository(client).getOrders(page = 2, perPage = 50, filter = filter)
                assertEquals(2, result.page.currentPage)
                assertFalse(result.page.hasNextPage)
                assertEquals(4L, result.page.total)
                assertEquals(9L, result.counts.all)
            } finally { client.close() }
        }
    }

    @Test
    fun preservesNullDatesAndUnknownStatusWithoutInventingValues() = runBlocking {
        val order = orderJson
            .replace("\"shoe.jpg\"", "null")
            .replace("\"shipped\"", "\"future_status\"")
            .replace("\"Shipped\"", "\"Awaiting pickup\"")
            .replace("{\"from\":\"2026-11-09\",\"to\":\"2026-11-11\"}", "null")
            .replace("\"2026-11-05T12:00:00Z\"", "null")
            .replace("\"2026-11-05T13:00:00Z\"", "null")
            .replace("\"2026-11-06T12:00:00Z\"", "null")
        val client = client(MockEngine { respond(pageJson(order = order), headers = jsonHeaders) })
        try {
            val result = repository(client).getOrders().page.data.single()
            assertEquals("future_status", result.status)
            assertEquals("Awaiting pickup", result.statusLabel)
            assertNull(result.estimatedDelivery)
            assertNull(result.imageUrl)
            assertNull(result.createdAt)
            assertNull(result.paidAt)
            assertNull(result.shippedAt)
            assertNull(result.completedAt)
            assertNull(result.deliveredAt)
        } finally { client.close() }
    }

    @Test
    fun mapsCompletedOrderWithReviewAndDeliveryTimestamp() = runBlocking {
        val order = orderJson
            .replace("\"shipped\"", "\"completed\"")
            .replace("\"Shipped\"", "\"Delivered\"")
            .replace("\"has_review\":false", "\"has_review\":true")
            .replace("\"delivered_at\":null", "\"delivered_at\":\"2026-11-07T12:00:00Z\"")
            .replace("\"completed_at\":null", "\"completed_at\":\"2026-11-07T13:00:00Z\"")
        val client = client(MockEngine { respond(pageJson(order = order), headers = jsonHeaders) })
        try {
            val result = repository(client).getOrders(filter = OrdersFilter.Completed).page.data.single()
            assertEquals("completed", result.status)
            assertEquals("Delivered", result.statusLabel)
            assertTrue(result.hasReview)
            assertEquals("2026-11-07T12:00:00Z", result.deliveredAt)
            assertEquals("2026-11-07T13:00:00Z", result.completedAt)
        } finally { client.close() }
    }

    @Test
    fun mapsEmptyOrdersAndZeroCounts() = runBlocking {
        val client = client(MockEngine {
            respond(pageJson(order = "", counts = """{"all":0,"active":0,"completed":0}""", lastPage = 1, total = 0), headers = jsonHeaders)
        })
        try {
            val result = repository(client).getOrders()
            assertTrue(result.page.data.isEmpty())
            assertFalse(result.page.hasNextPage)
            assertEquals(0L, result.page.total)
            assertEquals(0L, result.counts.all)
            assertEquals(0L, result.counts.active)
            assertEquals(0L, result.counts.completed)
        } finally { client.close() }
    }

    @Test
    fun rejectsMissingNamedCountsInsteadOfInventingTotals() = runBlocking {
        for (counts in listOf("{}", """{"all":9,"active":4}""", """{"active":4,"completed":5}""")) {
            val client = client(MockEngine { respond(pageJson(counts = counts), headers = jsonHeaders) })
            try {
                assertFailsWith<JsonConvertException> { repository(client).getOrders() }
            } finally { client.close() }
        }
    }

    @Test
    fun rejectsInvalidPaginationBeforeNetworkAccess() = runBlocking {
        val client = client(MockEngine { error("Invalid pagination reached network") })
        try {
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 51)) {
                assertFailsWith<IllegalArgumentException> {
                    repository(client).getOrders(page = page, perPage = perPage)
                }
            }
        } finally { client.close() }
    }

    @Test
    fun propagatesAuthenticationAndValidationErrors() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.UnprocessableEntity)) {
            val client = client(MockEngine {
                respond("""{"message":"Request rejected"}""", status = status, headers = jsonHeaders)
            })
            try {
                val exception = assertFailsWith<ClientRequestException> { repository(client).getOrders() }
                assertEquals(status, exception.response.status)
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

private fun pageJson(
    order: String = orderJson,
    counts: String = """{"completed":5,"all":9,"active":4}""",
    currentPage: Int = 1,
    lastPage: Int = 2,
    total: Long = 4,
) = """{"success":true,"message":"Orders retrieved successfully.","data":{
    "data":[$order],
    "links":{"first":null,"last":null,"prev":null,"next":null},
    "meta":{"current_page":$currentPage,"from":1,"last_page":$lastPage,"per_page":20,
        "total":$total,"links":[],"path":"https://example.test/api/v1/orders","to":1,"counts":$counts}
}}"""

private val orderJson = """{
    "id":81,"order_number":"PO10482","auction_id":51,"title":"Air Jordan 4",
    "image_url":"shoe.jpg","attributes":{"size":"EU 42","colorway":"Black / White"},"quantity":1,
    "amount_minor":185001,"currency":"MAD","status":"shipped","status_label":"Shipped",
    "estimated_delivery":{"from":"2026-11-09","to":"2026-11-11"},"delivered_at":null,
    "buyer":{"id":7,"name":"Buyer","username":null,"avatar_url":null},
    "seller":{"id":9,"name":"Seller","username":"seller","avatar_url":"avatar.jpg"},
    "has_review":false,"created_at":"2026-11-05T12:00:00Z","paid_at":"2026-11-05T13:00:00Z",
    "shipped_at":"2026-11-06T12:00:00Z","completed_at":null
}"""
