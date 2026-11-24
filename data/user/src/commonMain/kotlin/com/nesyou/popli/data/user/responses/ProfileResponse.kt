package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val id: String,
    val email: String,
    val name: String?,
    val emailVerifiedAt: String?,
    val username: String?,
    val phoneNumber: String?,
    val bio: String?,
    val avatarUrl: String?,
    val isVerifiedSeller: Boolean,
    val isTopSeller: Boolean,
    val notificationPreferences: Map<String, Boolean>?,
    val itemsForSaleCount: Long = 0,
    val soldAuctionCount: Long = 0,
    val reviewCount: Long = 0,
    val averageRating: Double? = null,
    val createdAt: String?,
    val updatedAt: String?,
)
