package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileListingResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("product_id")
    val productId: Long,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("current_bid_minor")
    val currentBidMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("status")
    val status: String,
    @SerialName("starts_at")
    val startsAt: String?,
    @SerialName("ends_at")
    val endsAt: String?,
    @SerialName("view_count")
    val viewCount: Long,
    @SerialName("favorite_count")
    val favoriteCount: Long,
    @SerialName("bid_count")
    val bidCount: Long,
    @SerialName("is_favorited")
    val isFavorited: Boolean,
    @SerialName("my_bid_minor")
    val myBidMinor: Long?,
    @SerialName("bid_status")
    val bidStatus: String?,
    @SerialName("seller")
    val seller: PublicUserResponse,
)
