package com.nesyou.popli.data.home

import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.HomeResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BannerMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun homePreservesBannerOrderAndOptionalDestinations() {
        val response = json.decodeFromString<HomeResponse>("""
            {"banners":[
                {"id":9,"title":"Summer collection","image_url":"https://cdn.example.com/summer.webp","destination_url":"https://example.com/summer"},
                {"id":2,"title":"Discover Popli","image_url":"https://cdn.example.com/popli.webp","destination_url":null}
            ],"auctions_for_you":[],"ending_soon":[]}
        """)
        val home = response.toDomain()
        assertEquals(listOf(9L, 2L), home.banners.map { it.id })
        assertEquals("Summer collection", home.banners.first().title)
        assertEquals("https://cdn.example.com/summer.webp", home.banners.first().imageUrl)
        assertEquals("https://example.com/summer", home.banners.first().destinationUrl)
        assertNull(home.banners.last().destinationUrl)
    }

    @Test
    fun emptyAndMissingBannersDoNotPreventHomeFromLoading() {
        listOf(
            """{"banners":[],"auctions_for_you":[],"ending_soon":[]}""",
            """{"auctions_for_you":[],"ending_soon":[]}""",
        ).forEach { payload ->
            assertTrue(json.decodeFromString<HomeResponse>(payload).toDomain().banners.isEmpty())
        }
    }
}
