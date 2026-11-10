package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String = "",
    @SerialName("username")
    val username: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("email")
    val email: String = "",
    @SerialName("email_verified_at")
    val emailVerifiedAt: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("is_verified")
    val isVerified: Boolean,
    @SerialName("is_top_seller")
    val isTopSeller: Boolean,
    @SerialName("rating")
    val rating: Double?,
    @SerialName("review_count")
    val reviewCount: Long,
    @SerialName("items_for_sale_count")
    val itemsForSaleCount: Long,
    @SerialName("items_sold_count")
    val itemsSoldCount: Long,
    @SerialName("followers_count")
    val followersCount: Long,
    @SerialName("following_count")
    val followingCount: Long,
    @SerialName("phone_number")
    val phoneNumber: String? = null,
    @SerialName("bio")
    val bio: String? = null,
)
