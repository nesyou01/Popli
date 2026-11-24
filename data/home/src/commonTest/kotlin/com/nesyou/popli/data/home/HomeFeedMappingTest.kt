package com.nesyou.popli.data.home

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeFeedMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsAuctionSellerToStringIdAndPreservesNullableIdentityFields() {
        val response = json.decodeFromString<AuctionSummaryResponse>("""{
            "id":51,"title":"Shoes","image_url":null,"current_bid_minor":12000,
            "currency":"MAD","bid_count":3,"ends_at":"2026-11-24T12:00:00Z",
            "is_favorited":false,
            "seller":{"id":9,"name":"Seller name","username":null,"avatar_url":null,"item_count":7}
        }""")
        val seller = response.toDomain().seller
        assertEquals<Any>("9", seller.id)
        assertEquals("Seller name", seller.name)
        assertNull(seller.username)
        assertNull(seller.avatarUrl)
    }

    @Test
    fun preservesUnknownSellingMethod() {
        val response = json.decodeFromString<HomeFeedCardResponse>("""
            {"productId":"12","sellingMethod":"future_method","auctionId":null,"offerId":"32",
             "title":"Item","imageUrl":null,"priceMinor":100,"currency":"MAD",
             "bidCount":null,"endsAt":null,"isFavorited":false,
             "seller":{"id":"01JSELLER000000000000000001","username":"seller","avatarUrl":"avatar.jpg"}}
        """)
        assertEquals("future_method", response.toDomain().sellingMethod)
    }

    @Test
    fun mapsMixedSellingMethodsAndPagination() {
        val response = json.decodeFromString<Api<List<HomeFeedCardResponse>>>("""{"success":true,"message":"Retrieved successfully.","data":
            [
              {"productId":"01JPRODUCT00000000000000001","sellingMethod":"auction","auctionId":"01JAUCTION00000000000000001","offerId":null,
               "title":"Sneakers","imageUrl":"shoe.jpg","priceMinor":12000,"currency":"MAD",
               "bidCount":3,"endsAt":"2026-11-07T12:00:00Z","isFavorited":true,
               "seller":{"id":"01JSELLER000000000000000001","username":"seller","avatarUrl":"avatar.jpg"}},
              {"productId":"11","sellingMethod":"fixed_price","auctionId":null,"offerId":"31",
               "title":"Watch","imageUrl":null,"priceMinor":25000,"currency":"MAD",
               "bidCount":null,"endsAt":null,"isFavorited":false,
               "seller":{"id":"01JSELLER000000000000000001","username":null,"avatarUrl":null}}
            ],"meta":{"page":2,"perPage":2,"total":6}
        }""")
        val page = response.toDomain { it.toDomain() }
        assertEquals(2, page.currentPage)
        assertEquals(3, page.lastPage)
        assertEquals(6L, page.total)
        val auction = page.data.first()
        assertEquals("auction", auction.sellingMethod)
        assertEquals("01JPRODUCT00000000000000001", auction.productId)
        assertEquals("01JAUCTION00000000000000001", auction.auctionId)
        assertNull(auction.offerId)
        assertEquals(12000L, auction.priceMinor)
        assertEquals(3L, auction.bidCount)
        assertEquals("seller", auction.seller.username)
        val fixedPrice = page.data.last()
        assertEquals("fixed_price", fixedPrice.sellingMethod)
        assertEquals("31", fixedPrice.offerId)
        assertEquals(25000L, fixedPrice.priceMinor)
        assertNull(fixedPrice.auctionId)
        assertNull(fixedPrice.bidCount)
        assertNull(fixedPrice.endsAt)
        assertNull(fixedPrice.imageUrl)
        assertNull(fixedPrice.seller.username)
        assertNull(fixedPrice.seller.avatarUrl)
    }
}
