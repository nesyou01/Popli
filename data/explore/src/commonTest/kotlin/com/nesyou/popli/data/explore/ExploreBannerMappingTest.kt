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
    fun explorePreservesBannersAlongsideExistingSections() {
        val response = json.decodeFromString<ExploreResponse>(payload("""
            "banners":[
                {"id":"01ARZ3NDEKTSV4RRFFQ69G5FAV","title":"Explore watches","imageUrl":"https://cdn.example.com/watch.webp","destinationUrl":null},
                {"id":"01ARZ3NDEKTSV4RRFFQ69G5FAW","title":"Shop sneakers","imageUrl":"https://cdn.example.com/shoes.webp","destinationUrl":"https://example.com/sneakers"}
            ],
        """))
        val explore = response.toDomain(categories = emptyList())
        assertEquals(listOf("01ARZ3NDEKTSV4RRFFQ69G5FAV", "01ARZ3NDEKTSV4RRFFQ69G5FAW"), explore.banners.map { it.id })
        assertEquals("Explore watches", explore.banners.first().title)
        assertEquals("https://cdn.example.com/watch.webp", explore.banners.first().imageUrl)
        assertNull(explore.banners.first().destinationUrl)
        assertEquals("https://example.com/sneakers", explore.banners.last().destinationUrl)
        assertEquals(4L, explore.cartItemCount)
        assertEquals(2L, explore.unreadNotificationCount)
    }

    @Test
    fun exploreSupportsEmptyAndMissingBannerLists() {
        listOf("", "\"banners\":[],").forEach { banners ->
            val response = json.decodeFromString<ExploreResponse>(payload(banners))
            assertTrue(response.toDomain(categories = emptyList()).banners.isEmpty())
        }
    }

    private fun payload(banners: String) = """
        {$banners "trending_auctions":[],"top_sellers":[],"new_arrivals":[],
         "unread_notification_count":2,"cart_item_count":4,"server_time":null}
    """
}
