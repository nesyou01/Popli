package com.nesyou.popli.data.explore

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.explore.repositories.ExploreRepositoryImpl
import com.nesyou.popli.data.home.sources.CategoryDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExploreRepositoryTest {
    @Test
    fun summaryUsesCategoryIdWithoutPaginationAndLoadsCategoriesSeparately() = runTest {
        val paths = mutableListOf<String>()
        HttpClient(MockEngine { request ->
            paths += request.url.encodedPath
            val body = when (request.url.encodedPath) {
                "/api/v1/explore" -> {
                    assertEquals(setOf("categoryId"), request.url.parameters.names())
                    assertEquals("category-ulid", request.url.parameters["categoryId"])
                    """{"success":true,"data":{"banners":[],"trendingAuctions":[],"newArrivals":[],"topSellers":[],"serverTime":"2026-11-23T12:00:00Z"}}"""
                }
                "/api/v1/categories" ->
                    """{"success":true,"data":[],"meta":{"page":1,"perPage":8,"total":0}}"""
                else -> error("Unexpected request")
            }
            respond(content = body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) {
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json() }
        }.use { client ->
            val repository = ExploreRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(io = StandardTestDispatcher(testScheduler)),
                categoryDataSource = CategoryDataSource(client),
            )
            assertTrue(repository.getExplore(categoryId = "category-ulid").categories.isEmpty())
            assertEquals(listOf("/api/v1/explore", "/api/v1/categories"), paths)
        }
    }

    @Test
    fun pagesUseCamelCaseParametersAndTopLevelMetadata() = runTest {
        HttpClient(MockEngine { request ->
            assertEquals("2", request.url.parameters["page"])
            assertEquals("6", request.url.parameters["perPage"])
            assertNull(request.url.parameters["per_page"])
            val body = when (request.url.encodedPath) {
                "/api/v1/explore/new-arrivals" -> {
                    assertEquals("category-ulid", request.url.parameters["categoryId"])
                    """{"success":true,"data":[{"productId":"product-ulid","sellingMethod":"auction","auctionId":"auction-ulid","offerId":null,"title":"Watch","imageUrl":null,"priceMinor":1200,"currency":"MAD","bidCount":0,"endsAt":"2026-11-24T12:00:00Z","isFavorited":false,"seller":{"id":"seller-ulid","username":null,"avatarUrl":null}}],"meta":{"page":2,"perPage":6,"total":7}}"""
                }
                "/api/v1/explore/top-sellers" -> {
                    assertNull(request.url.parameters["categoryId"])
                    """{"success":true,"data":[{"id":"seller-ulid","username":null,"avatarUrl":null,"itemCount":2}],"meta":{"page":2,"perPage":6,"total":7}}"""
                }
                else -> error("Unexpected request")
            }
            respond(content = body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) {
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json() }
        }.use { client ->
            val repository = ExploreRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(io = StandardTestDispatcher(testScheduler)),
                categoryDataSource = CategoryDataSource(client),
            )
            val arrivals = repository.getNewArrivals(categoryId = "category-ulid", page = 2, perPage = 6)
            assertEquals("auction-ulid", arrivals.data.single().auctionId)
            assertEquals(2, arrivals.currentPage)
            assertEquals(false, arrivals.hasNextPage)
            val sellers = repository.getTopSellers(page = 2, perPage = 6)
            assertEquals("seller-ulid", sellers.data.single().id)
            assertNull(sellers.data.single().username)
            assertEquals(2, sellers.currentPage)
            assertEquals(false, sellers.hasNextPage)
        }
    }
}
