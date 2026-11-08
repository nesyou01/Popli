package com.nesyou.popli.data.home.responses

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeResponse(
    @SerialName("auctions_for_you")
    val auctionsForYou: List<AuctionSummaryResponse>,
    @SerialName("ending_soon")
    val endingSoon: List<AuctionSummaryResponse>,
    val banners: List<BannerResponse> = emptyList(),
)
