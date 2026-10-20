package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeResponse(
    @SerialName("categories")
    val categories: List<CategoryResponse>,
    @SerialName("live_now")
    val liveNow: List<LiveShowCardResponse>,
    @SerialName("auctions_for_you")
    val auctionsForYou: List<AuctionCardResponse>,
    @SerialName("ending_soon")
    val endingSoon: List<AuctionCardResponse>,
    @SerialName("recommended_live_shows")
    val recommendedLiveShows: List<LiveShowCardResponse>,
)
