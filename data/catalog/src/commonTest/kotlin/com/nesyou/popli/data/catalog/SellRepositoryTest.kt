package com.nesyou.popli.data.catalog

import com.nesyou.popli.data.catalog.repositories.SellRepositoryImpl
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.ListingDelivery
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.ListingPricing
import com.nesyou.popli.domain.sell.models.SellingMethod
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class SellRepositoryTest {
    @Test
    fun uploadsAuctionShippingAndMediaWithExactMinorAmounts() = runBlocking<Unit> {
        val client = client { request ->
            assertEquals("/api/v1/listings", request.url.encodedPath)
            assertEquals(HttpMethod.Post, request.method)
            assertEquals(ContentType.MultiPart.FormData, request.body.contentType?.withoutParameters())
            val body = request.body.toByteArray().decodeToString()
            assertField(body, "selling_method", "auction")
            assertField(body, "starting_price_minor", "50001")
            assertField(body, "minimum_increment_minor", "5000")
            assertField(body, "starts_at", "2030-01-01T10:00:00Z")
            assertField(body, "ends_at", "2030-01-02T10:00:00Z")
            assertField(body, "currency", "MAD")
            assertField(body, "condition", "like_new")
            assertField(body, "category_id", "01ARZ3NDEKTSV4RRFFQ69G5FAV")
            assertField(body, "title", "Sneakers")
            assertField(body, "description", "Original box")
            assertField(body, "delivery_method", "shipping")
            assertField(body, "package_weight_kg", "1.2")
            assertField(body, "package_length_cm", "32.0")
            assertField(body, "package_width_cm", "22.0")
            assertField(body, "package_height_cm", "12.0")
            assertField(body, "shipping_region", "MA")
            assertField(body, "attributes[packaging]", "original_box")
            assertTrue(body.contains("name=images[]") || body.contains("name=\"images[]\""))
            assertTrue(body.contains("filename=\"shoe.jpg\""))
            assertTrue(body.contains("Content-Type: image/jpeg", ignoreCase = true))
            assertTrue(body.contains("photo-bytes"))
            assertTrue(body.contains("video-bytes"))
            assertFalse(body.contains("name=price_minor"))
            response("auction", "scheduled")
        }
        try {
            val result = repository(client).createListing(command().copy(
                delivery = ListingDelivery.Shipping(1.2, 32.0, 22.0, 12.0),
                video = ListingMedia("clip.mp4", "video/mp4", "video-bytes".encodeToByteArray()),
                attributes = mapOf("packaging" to "original_box"),
            ))
            assertEquals(51L, result.id)
            assertEquals(21L, result.productId)
            assertEquals(SellingMethod.Auction, result.sellingMethod)
            assertEquals("scheduled", result.status)
        } finally { client.close() }
    }

    @Test
    fun fixedPricePickupOmitsProhibitedAuctionAndShippingFields() = runBlocking<Unit> {
        val client = client { request ->
            val body = request.body.toByteArray().decodeToString()
            assertField(body, "selling_method", "fixed_price")
            assertField(body, "price_minor", "125099")
            assertField(body, "delivery_method", "local_pickup")
            listOf("starting_price_minor", "minimum_increment_minor", "starts_at", "ends_at",
                "package_weight_kg", "package_length_cm", "shipping_region", "video").forEach {
                assertFalse(body.contains("name=$it"), it)
                assertFalse(body.contains("name=\"$it\""), it)
            }
            response("fixed_price", "active")
        }
        try {
            val result = repository(client).createListing(command().copy(pricing = ListingPricing.FixedPrice(125099)))
            assertEquals(SellingMethod.FixedPrice, result.sellingMethod)
            assertEquals("active", result.status)
        } finally { client.close() }
    }

    @Test
    fun rejectsInvalidMediaBeforeNetwork() = runBlocking<Unit> {
        val client = client { error("Invalid upload reached network") }
        try {
            val invalid = listOf(
                command().copy(images = emptyList()),
                command().copy(images = List(11) { photo() }),
                command().copy(images = listOf(photo().copy(bytes = byteArrayOf()))),
                command().copy(images = listOf(photo().copy(fileName = "bad\r\nname.jpg"))),
                command().copy(images = listOf(photo().copy(contentType = "text/plain"))),
                command().copy(images = listOf(photo().copy(bytes = ByteArray(5120 * 1024 + 1)))),
            )
            invalid.forEach { input ->
                assertFailsWith<IllegalArgumentException> { repository(client).createListing(input) }
            }
        } finally { client.close() }
    }

    @Test
    fun propagatesValidationFailure() = runBlocking<Unit> {
        val client = client { respond("""{"message":"Invalid category","errors":{"category_id":["Invalid"]}}""",
            HttpStatusCode.UnprocessableEntity, headersOf(HttpHeaders.ContentType, "application/json")) }
        try {
            assertFailsWith<ClientRequestException> { repository(client).createListing(command()) }
        } finally { client.close() }
    }

    private fun command() = CreateListing(
        categoryId = "01ARZ3NDEKTSV4RRFFQ69G5FAV",
        title = "Sneakers", description = "Original box", condition = ProductCondition.LikeNew,
        pricing = ListingPricing.Auction(50001, 5000,
            Instant.parse("2030-01-01T10:00:00Z"), Instant.parse("2030-01-02T10:00:00Z")),
        images = listOf(photo()), delivery = ListingDelivery.LocalPickup,
    )

    private fun photo() = ListingMedia("shoe.jpg", "image/jpeg", "photo-bytes".encodeToByteArray())
    private fun repository(client: HttpClient) = SellRepositoryImpl(client, AppDispatchers())

    private fun client(handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(io.ktor.client.request.HttpRequestData) -> io.ktor.client.request.HttpResponseData) =
        HttpClient(MockEngine(handler)) {
            expectSuccess = true
            defaultRequest { url("https://example.com/api/v1/"); contentType(ContentType.Application.Json) }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }

    private fun io.ktor.client.engine.mock.MockRequestHandleScope.response(method: String, status: String) =
        respond("""{"success":true,"message":"Listing created successfully.","data":{"listing":{
            "id":51,"product_id":21,"selling_method":"$method","status":"$status","title":"Sneakers",
            "images":[],"delivery":null,"video":null,"attributes":{}}}}""",
            HttpStatusCode.Created, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun assertField(body: String, name: String, value: String) {
        val part = body.split("\r\n--").singleOrNull {
            val headers = it.substringBefore("\r\n\r\n") + "\r\n"
            headers.contains("name=$name\r\n") || headers.contains("name=\"$name\"\r\n")
        }
        assertNotNull(part, "Missing multipart field $name")
        assertEquals(value, part.substringAfter("\r\n\r\n"), "Multipart field $name")
    }
}
