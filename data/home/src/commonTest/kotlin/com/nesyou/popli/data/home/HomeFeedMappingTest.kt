package com.nesyou.popli.data.home

import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeFeedMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun preservesUnknownSellingMethod() {
        val response = json.decodeFromString<HomeFeedCardResponse>("""
            {"id":3,"product_id":12,"selling_method":"future_method","auction_id":null,"offer_id":32,
             "title":"Item","image_url":null,"price_minor":100,"currency":"MAD",
             "bid_count":null,"ends_at":null,"is_favorited":false,
             "seller":{"id":5,"username":"seller","avatar_url":"avatar.jpg"}}
        """)
        assertEquals("future_method", response.toDomain().sellingMethod)
    }

    @Test
    fun mapsMixedSellingMethodsAndPagination() {
        val response = json.decodeFromString<Api<PageResponse<HomeFeedCardResponse>>>("""{"success":true,"message":"Retrieved successfully.","data":
            {"data":[
              {"id":1,"product_id":10,"selling_method":"auction","auction_id":20,"offer_id":null,
               "title":"Sneakers","image_url":"shoe.jpg","price_minor":12000,"currency":"MAD",
               "bid_count":3,"ends_at":"2026-11-07T12:00:00Z","is_favorited":true,
               "seller":{"id":5,"username":"seller","avatar_url":"avatar.jpg"}},
              {"id":2,"product_id":11,"selling_method":"fixed_price","auction_id":null,"offer_id":31,
               "title":"Watch","image_url":null,"price_minor":25000,"currency":"MAD",
               "bid_count":null,"ends_at":null,"is_favorited":false,
               "seller":{"id":5,"username":"seller","avatar_url":"avatar.jpg"}}
            ],"links":{"next":"?page=3"},
            "meta":{"current_page":2,"last_page":3,"per_page":2,"total":6}}
        }""").data!!
        val page = response.toDomain { it.toDomain() }
        assertEquals(2, page.currentPage)
        assertEquals(3, page.lastPage)
        assertEquals(6L, page.total)
        val auction = page.data.first()
        assertEquals("auction", auction.sellingMethod)
        assertEquals(10L, auction.productId)
        assertEquals(20L, auction.auctionId)
        assertNull(auction.offerId)
        assertEquals(12000L, auction.priceMinor)
        assertEquals(3L, auction.bidCount)
        assertEquals("seller", auction.seller.username)
        val fixedPrice = page.data.last()
        assertEquals("fixed_price", fixedPrice.sellingMethod)
        assertEquals(31L, fixedPrice.offerId)
        assertEquals(25000L, fixedPrice.priceMinor)
        assertNull(fixedPrice.auctionId)
        assertNull(fixedPrice.bidCount)
        assertNull(fixedPrice.endsAt)
        assertNull(fixedPrice.imageUrl)
    }
}
