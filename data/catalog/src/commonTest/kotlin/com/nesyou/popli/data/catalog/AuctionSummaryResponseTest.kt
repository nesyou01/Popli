package com.nesyou.popli.data.catalog

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuctionSummaryResponseTest {
    private val json = Json { ignoreUnknownKeys = true }
    @Test
    fun acceptsProfileAuctionWithNullableEndTimeAndSellerDetails() {
        val response = json.decodeFromString<AuctionSummaryResponse>("""
            {
                "id": 51, "title": "Air Jordan 4", "image_url": null,
                "current_bid_minor": 185001, "currency": "MAD", "bid_count": 12,
                "ends_at": null, "is_favorited": false,
                "seller": {"id": 9, "name": "Seller", "username": null, "avatar_url": null}
            }
        """.trimIndent())
        assertEquals(51L, response.id)
        assertNull(response.endsAt)
        assertEquals("Seller", response.seller.name)
        assertNull(response.seller.username)
        assertNull(response.seller.avatarUrl)
    }

    @Test
    fun decodesHomeAuctionWithoutProfileFields() {
        val response = json.decodeFromString<AuctionSummaryResponse>("""
            {
                "id": 8, "title": "Watch", "image_url": "watch.jpg",
                "current_bid_minor": 50000, "currency": "MAD", "bid_count": 3,
                "ends_at": "2026-11-08T12:00:00Z", "is_favorited": true,
                "seller": {"id": 9, "username": "seller", "avatar_url": "avatar.jpg", "item_count": 7}
            }
        """.trimIndent())
        assertEquals(8L, response.id)
        assertEquals(50000L, response.currentBidMinor)
        assertEquals("2026-11-08T12:00:00Z", response.endsAt)
        assertEquals("seller", response.seller.username)
        assertEquals("avatar.jpg", response.seller.avatarUrl)
        assertEquals(7L, response.seller.itemCount)
        assertNull(response.productId)
        assertNull(response.status)
        assertNull(response.startsAt)
        assertNull(response.viewCount)
        assertNull(response.favoriteCount)
        assertNull(response.myBidMinor)
        assertNull(response.bidStatus)
    }
}
