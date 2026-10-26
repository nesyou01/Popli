package com.nesyou.popli.data.auction.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuctionSellerResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("username")
    val username: String?,
    @SerialName("avatar_url")
    val avatarUrl: String?,
    @SerialName("is_verified")
    val isVerified: Boolean,
    @SerialName("rating")
    val rating: Double?,
    @SerialName("review_count")
    val reviewCount: Long,
    @SerialName("created_at")
    val createdAt: String,
)
