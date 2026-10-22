package com.nesyou.popli.data.reels.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReelListingResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("product_id")
    val productId: Long,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("current_bid_minor")
    val currentBidMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("status")
    val status: String,
    @SerialName("starts_at")
    val startsAt: String? = null,
    @SerialName("ends_at")
    val endsAt: String? = null,
    @SerialName("is_available")
    val isAvailable: Boolean,
)
