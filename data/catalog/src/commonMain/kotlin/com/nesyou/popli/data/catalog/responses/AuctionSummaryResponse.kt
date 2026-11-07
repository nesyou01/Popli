package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.core.responses.PublicUserResponse

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuctionSummaryResponse(
    @SerialName("id")
    val id: Long,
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
    val endsAt: String? = null,
    @SerialName("is_favorited")
    val isFavorited: Boolean,
    @SerialName("seller")
    val seller: PublicUserResponse,
    @SerialName("product_id")
    val productId: Long? = null,
    @SerialName("status")
    val status: String? = null,
    @SerialName("starts_at")
    val startsAt: String? = null,
    @SerialName("view_count")
    val viewCount: Long? = null,
    @SerialName("favorite_count")
    val favoriteCount: Long? = null,
    @SerialName("my_bid_minor")
    val myBidMinor: Long? = null,
    @SerialName("bid_status")
    val bidStatus: String? = null,
)
