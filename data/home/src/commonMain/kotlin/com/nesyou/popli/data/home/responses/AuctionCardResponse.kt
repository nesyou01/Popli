package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuctionCardResponse(
    @SerialName("id")
    val id: String,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("current_bid_minor")
    val currentBidMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("bid_count")
    val bidCount: Long,
    @SerialName("ends_at")
    val endsAt: String,
    @SerialName("is_favorited")
    val isFavorited: Boolean,
    @SerialName("seller")
    val seller: SellerResponse,
)
