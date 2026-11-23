package com.nesyou.popli.data.home

import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.BannerResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BannerMappingTest {
    @Test
    fun decodesNestBannersWithStringIdsAndOptionalDestinations() {
        val banners = Json.decodeFromString<List<BannerResponse>>("""
            [
                {"id":"01ARZ3NDEKTSV4RRFFQ69G5FAV","title":"Summer collection","imageUrl":"https://cdn.example.com/summer.webp","destinationUrl":"https://example.com/summer"},
                {"id":"01ARZ3NDEKTSV4RRFFQ69G5FAW","title":"Discover Popli","imageUrl":"https://cdn.example.com/popli.webp","destinationUrl":null}
            ]
        """).map { it.toDomain() }
        assertEquals(listOf("01ARZ3NDEKTSV4RRFFQ69G5FAV", "01ARZ3NDEKTSV4RRFFQ69G5FAW"), banners.map { it.id })
        assertEquals("Summer collection", banners.first().title)
        assertEquals("https://cdn.example.com/summer.webp", banners.first().imageUrl)
        assertEquals("https://example.com/summer", banners.first().destinationUrl)
        assertNull(banners.last().destinationUrl)
    }
}
