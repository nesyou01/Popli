package com.nesyou.popli.data.home

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.home.repositories.HomeRepositoryImpl
import com.nesyou.popli.data.home.sources.CategoryDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeRepositoryTest {
    @Test
    fun loadsNestSummaryWithCategoryFilterAndStringAuctionIds() = runTest {
        val categoryId = "01ARZ3NDEKTSV4RRFFQ69G5FAV"
        val auctionId = "01ARZ3NDEKTSV4RRFFQ69G5FAW"
        val productId = "01ARZ3NDEKTSV4RRFFQ69G5FAX"
        val card = """
            {"productId":"$productId","sellingMethod":"auction","offerId":null,
             "auctionId":"$auctionId","title":"Watch","imageUrl":null,
             "priceMinor":12500,"currency":"MAD","bidCount":7,
             "endsAt":"2026-11-24T12:00:00.000Z","isFavorited":true,
             "seller":{"id":"01ARZ3NDEKTSV4RRFFQ69G5FAY","username":null,"avatarUrl":null}}
        """.trimIndent()
        HttpClient(MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/home", request.url.encodedPath)
            assertEquals(setOf("categoryId"), request.url.parameters.names())
            assertEquals(categoryId, request.url.parameters["categoryId"])
            respond(
                content = """{"success":true,"data":{"banners":[{"id":"01ARZ3NDEKTSV4RRFFQ69G5FAZ","title":"Summer collection","imageUrl":"https://cdn.example.com/banner.webp","destinationUrl":"https://example.com/summer"},{"id":"01ARZ3NDEKTSV4RRFFQ69G5FB0","title":"Discover Popli","imageUrl":"https://cdn.example.com/popli.webp","destinationUrl":null}],"popularAuctions":[$card],"endingSoon":[$card],"serverTime":"2026-11-23T12:00:00.000Z"}}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json() }
        }.use { client ->
            val repository = HomeRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(io = StandardTestDispatcher(testScheduler)),
                categoryDataSource = CategoryDataSource(client),
            )
            val home = repository.getHome(categoryId)
            assertEquals(listOf("01ARZ3NDEKTSV4RRFFQ69G5FAZ", "01ARZ3NDEKTSV4RRFFQ69G5FB0"), home.banners.map { it.id })
            assertEquals("Summer collection", home.banners.first().title)
            assertEquals("https://cdn.example.com/banner.webp", home.banners.first().imageUrl)
            assertEquals("https://example.com/summer", home.banners.first().destinationUrl)
            assertNull(home.banners.last().destinationUrl)
            val auction = home.popularAuctions.single()
            assertEquals(auctionId, auction.auctionId)
            assertEquals(productId, auction.productId)
            assertEquals(12500L, auction.priceMinor)
            assertEquals(7L, auction.bidCount)
            assertEquals("2026-11-24T12:00:00.000Z", auction.endsAt)
            assertEquals("MAD", auction.currency)
            assertEquals("Watch", auction.title)
            assertEquals("auction", auction.sellingMethod)
            assertTrue(auction.isFavorited)
            assertNull(auction.imageUrl)
            assertNull(auction.offerId)
            assertNull(auction.seller.username)
            assertNull(auction.seller.avatarUrl)
            assertEquals(listOf(auction), home.endingSoon)
            assertEquals("2026-11-23T12:00:00.000Z", home.serverTime)
        }
    }

    @Test
    fun loadsEmptySummaryWithoutCategoryOrLegacyFields() = runTest {
        HttpClient(MockEngine { request ->
            assertTrue(request.url.parameters.isEmpty())
            respond(
                content = """{"success":true,"data":{"banners":[],"popularAuctions":[],"endingSoon":[],"serverTime":"2026-11-23T12:00:00.000Z"}}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json() }
        }.use { client ->
            val home = HomeRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(io = StandardTestDispatcher(testScheduler)),
                categoryDataSource = CategoryDataSource(client),
            ).getHome()
            assertTrue(home.banners.isEmpty())
            assertTrue(home.popularAuctions.isEmpty())
            assertTrue(home.endingSoon.isEmpty())
        }
    }
}
