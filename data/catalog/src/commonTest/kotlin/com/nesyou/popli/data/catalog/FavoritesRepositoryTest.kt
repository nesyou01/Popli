package com.nesyou.popli.data.catalog

import com.nesyou.popli.data.catalog.repositories.FavoritesRepositoryImpl
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.domain.favorites.models.FavoriteType
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoritesRepositoryTest {
    @Test
    fun mapsMixedFavoritesWithCountsAndDistinctProductAndAuctionIds() = runBlocking {
        val client = client { request ->
            assertEquals("/api/v1/profile/favorites", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["per_page"])
            assertEquals("all", request.url.parameters["type"])
            response(mixedPage)
        }
        try {
            val result = repository(client).getFavorites()
            assertEquals(8L, result.counts.all)
            assertEquals(3L, result.counts.auctions)
            assertEquals(5L, result.counts.products)
            assertEquals(8L, result.page.total)
            assertTrue(result.page.hasNextPage)
            val auction = result.page.data[0]
            assertEquals(51L, auction.id)
            assertEquals(21L, auction.productId)
            assertEquals(FavoriteType.Auction, auction.type)
            assertEquals("42", auction.attributes["size"])
            assertEquals(78001L, auction.priceMinor)
            assertTrue(auction.canView)
            assertTrue(auction.isEndingSoon)
            assertEquals("New with box", auction.conditionLabel)
            assertEquals("2026-11-05T10:00:00Z", auction.savedAt)
            val auctionDetails = requireNotNull(auction.auction)
            assertTrue(auctionDetails.canBid)
            assertEquals(2L, auctionDetails.bidCount)
            assertNull(auctionDetails.myBidMinor)
            assertNull(auction.offer)
            val product = result.page.data[1]
            assertEquals(FavoriteType.Product, product.type)
            assertEquals(449099L, product.priceMinor)
            assertNull(product.auction)
            assertNull(product.imageUrl)
            assertNull(product.seller.username)
            val offer = requireNotNull(product.offer)
            assertTrue(offer.canPurchase)
            assertTrue(offer.isInStock)
            assertEquals(2L, offer.availableQuantity)
            assertEquals("45mm", offer.variants.single().attributes["size"])
            assertTrue(offer.variants.single().isAvailable)
        } finally { client.close() }
    }

    @Test
    fun keepsAggregateCountsSeparateFromFilteredPaginationTotal() = runBlocking {
        val filteredPage = mixedPage.replace("$auction,$product", auction)
            .replace("\"total\":8", "\"total\":3")
        val client = client { response(filteredPage) }
        try {
            val result = repository(client).getFavorites(filter = FavoritesFilter.Auctions)
            assertEquals(3L, result.page.total)
            assertEquals(8L, result.counts.all)
            assertEquals(5L, result.counts.products)
            assertEquals(FavoriteType.Auction, result.page.data.single().type)
        } finally { client.close() }
    }

    @Test
    fun sendsEachFilterAndSupportsMaximumPageSize() = runBlocking {
        for ((filter, wireValue) in listOf(
            FavoritesFilter.All to "all",
            FavoritesFilter.Auctions to "auctions",
            FavoritesFilter.Products to "products",
        )) {
            val client = client { request ->
                assertEquals("2", request.url.parameters["page"])
                assertEquals("50", request.url.parameters["per_page"])
                assertEquals(wireValue, request.url.parameters["type"])
                response(emptyPage)
            }
            try {
                val result = repository(client).getFavorites(page = 2, perPage = 50, filter = filter)
                assertTrue(result.page.data.isEmpty())
                assertFalse(result.page.hasNextPage)
                assertEquals(0L, result.counts.all)
            } finally { client.close() }
        }
    }

    @Test
    fun preservesNullablePriceAndMissingOfferOnUnavailableProduct() = runBlocking {
        val unavailable = product.replace("\"449099\"", "null")
            .replace("\"currency\":\"MAD\"", "\"currency\":null")
            .replace("\"can_view\":true", "\"can_view\":false")
            .replace(offer, "null")
        val client = client { response(mixedPage.replace("$auction,$product", unavailable)) }
        try {
            val item = repository(client).getFavorites().page.data.single()
            assertNull(item.priceMinor)
            assertNull(item.currency)
            assertNull(item.offer)
            assertFalse(item.canView)
            assertTrue(item.attributes.isEmpty())
        } finally { client.close() }
    }

    @Test
    fun savesAndRemovesUsingCorrectResourceIdsAndMethods() = runBlocking {
        val requests = mutableListOf<Pair<String, HttpMethod>>()
        val client = client { request ->
            requests += request.url.encodedPath to request.method
            response("""{"success":true,"message":"Updated","data":null}""")
        }
        try {
            val repository = repository(client)
            repository.setAuctionFavorite(auctionId = "51", isFavorite = true)
            repository.setAuctionFavorite(auctionId = "51", isFavorite = false)
            repository.setProductFavorite(productId = "21", isFavorite = true)
            repository.setProductFavorite(productId = "21", isFavorite = false)
            assertEquals(listOf(
                "/api/v1/listings/51/favorite" to HttpMethod.Put,
                "/api/v1/listings/51/favorite" to HttpMethod.Delete,
                "/api/v1/products/21/favorite" to HttpMethod.Put,
                "/api/v1/products/21/favorite" to HttpMethod.Delete,
            ), requests)
        } finally { client.close() }
    }

    @Test
    fun rejectsInvalidPaginationBeforeNetwork() = runBlocking {
        val client = client { error("Invalid pagination reached network") }
        try {
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 51)) {
                assertFailsWith<IllegalArgumentException> {
                    repository(client).getFavorites(page = page, perPage = perPage)
                }
            }
        } finally { client.close() }
    }

    @Test
    fun propagatesAuthenticationAndMutationErrors() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.NotFound, HttpStatusCode.UnprocessableEntity)) {
            val client = client { response("""{"message":"Rejected"}""", status) }
            try {
                val repository = repository(client)
                assertFailsWith<ClientRequestException> { repository.getFavorites() }
                assertFailsWith<ClientRequestException> { repository.setAuctionFavorite(auctionId = "51", isFavorite = true) }
                assertFailsWith<ClientRequestException> { repository.setProductFavorite(productId = "21", isFavorite = false) }
            } finally { client.close() }
        }
    }

    private fun repository(client: HttpClient) = FavoritesRepositoryImpl(
        httpClient = client,
        appDispatchers = AppDispatchers(),
    )

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        HttpClient(MockEngine(handler)) {
            expectSuccess = true
            defaultRequest { url("https://example.com/api/v1/") }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }

    private fun MockRequestHandleScope.response(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(content = body, status = status, headers = headersOf(HttpHeaders.ContentType, "application/json"))

    private val seller = """{"id":2,"name":"Seller","username":null,"avatar_url":null}"""
    private val auction = """{
        "id":51,"type":"auction","product_id":21,"selling_method":"auction",
        "saved_at":"2026-11-05T10:00:00Z","title":"Sneakers","image_url":"https://example.com/shoes.jpg",
        "condition":"new","condition_label":"New with box","attributes":{"size":"42"},
        "is_favorited":true,"price_minor":78001,"currency":"MAD","can_view":true,"is_ending_soon":true,
        "auction":{"id":51,"status":"active","starts_at":"2026-11-05T09:00:00Z",
            "ends_at":"2026-11-05T11:00:00Z","current_bid_minor":78001,"bid_count":2,
            "my_bid_minor":null,"bid_status":"none","can_bid":true},"offer":null,"seller":$seller
    }"""
    private val offer = """{"id":31,"is_active":true,"available_quantity":2,"is_in_stock":true,
        "can_purchase":true,"variants":[{"id":41,"name":"45mm","attributes":{"size":"45mm"},
            "available_quantity":2,"is_available":true}]}"""
    private val product = """{
        "id":22,"type":"product","product_id":22,"selling_method":"fixed_price","saved_at":null,
        "title":"Watch","image_url":null,"condition":"new","condition_label":"New","attributes":{},
        "is_favorited":true,"price_minor":"449099","currency":"MAD","can_view":true,
        "is_ending_soon":false,"auction":null,"offer":$offer,"seller":$seller
    }"""
    private val mixedPage = """{"success":true,"message":"Favorites retrieved successfully.","data":{"data":[$auction,$product],"links":{"next":"https://example.com/?page=2"},
        "meta":{"current_page":1,"last_page":4,"per_page":2,"total":8,"counts":{"all":8,"auctions":3,"products":5}}}}"""
    private val emptyPage = """{"success":true,"message":"Favorites retrieved successfully.","data":{"data":[],"links":{},"meta":{"current_page":2,"last_page":1,"per_page":50,
        "total":0,"counts":{"all":0,"auctions":0,"products":0}}}}"""
}
