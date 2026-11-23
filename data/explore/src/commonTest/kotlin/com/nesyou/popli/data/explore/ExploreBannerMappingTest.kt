package com.nesyou.popli.data.explore

import com.nesyou.popli.data.explore.mappers.toDomain
import com.nesyou.popli.data.explore.responses.ExploreResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExploreBannerMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun explorePreservesBackendSummary() {
        val response = json.decodeFromString<ExploreResponse>("""
            {
              "banners":[{"id":"banner","title":"Explore watches","imageUrl":"https://cdn.example.com/watch.webp","destinationUrl":null}],
              "trendingAuctions":[$card],
              "newArrivals":[$card],
              "topSellers":[{"id":"01ARZ3NDEKTSV4RRFFQ69G5FAV","username":null,"avatarUrl":null,"itemCount":3}],
              "serverTime":"2026-11-23T12:00:00Z"
            }
        """)
        val explore = response.toDomain(categories = emptyList())
        assertEquals("banner", explore.banners.single().id)
        assertNull(explore.banners.single().destinationUrl)
        assertEquals("2026-11-23T12:00:00Z", explore.serverTime)
        assertEquals("auction-ulid", explore.trendingAuctions.single().auctionId)
        assertEquals("product-ulid", explore.newArrivals.single().productId)
        assertEquals(12500L, explore.newArrivals.single().priceMinor)
        assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAV", explore.topSellers.single().id)
        assertNull(explore.topSellers.single().username)
        assertNull(explore.topSellers.single().avatarUrl)
        assertEquals(3L, explore.topSellers.single().itemCount)
    }

    @Test
    fun exploreSupportsEmptySections() {
        val response = json.decodeFromString<ExploreResponse>("""
            {"banners":[],"trendingAuctions":[],"topSellers":[],"newArrivals":[],"serverTime":"2026-11-23T12:00:00Z"}
        """)
        val explore = response.toDomain(categories = emptyList())
        assertTrue(explore.banners.isEmpty())
        assertTrue(explore.newArrivals.isEmpty())
        assertTrue(explore.topSellers.isEmpty())
    }

    private val card = """
        {"productId":"product-ulid","sellingMethod":"auction","offerId":null,
         "auctionId":"auction-ulid","title":"Watch","imageUrl":null,"priceMinor":12500,
         "currency":"MAD","bidCount":2,"endsAt":"2026-11-24T12:00:00Z","isFavorited":true,
         "seller":{"id":"seller-ulid","username":null,"avatarUrl":null}}
    """
}
