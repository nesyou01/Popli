package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LiveShowCardResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("thumbnail_url")
    val thumbnailUrl: String,
    @SerialName("status")
    val status: String,
    @SerialName("viewer_count")
    val viewerCount: Long,
    @SerialName("seller")
    val seller: SellerResponse,
    @SerialName("active_auction")
    val activeAuction: AuctionCardResponse? = null,
)
