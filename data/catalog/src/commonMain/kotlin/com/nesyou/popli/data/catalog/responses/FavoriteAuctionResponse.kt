package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FavoriteAuctionResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("status")
    val status: String,
    @SerialName("starts_at")
    val startsAt: String?,
    @SerialName("ends_at")
    val endsAt: String?,
    @SerialName("current_bid_minor")
    val currentBidMinor: Long,
    @SerialName("bid_count")
    val bidCount: Long,
    @SerialName("my_bid_minor")
    val myBidMinor: Long?,
    @SerialName("bid_status")
    val bidStatus: String?,
    @SerialName("can_bid")
    val canBid: Boolean,
)
