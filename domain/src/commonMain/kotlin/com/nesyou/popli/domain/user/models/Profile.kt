package com.nesyou.popli.domain.user.models

data class Profile(
    val id: String,
    val name: String = "",
    val username: String? = null,
    val avatarUrl: String? = null,
    val email: String = "",
    val emailVerifiedAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val phoneNumber: String? = null,
    val bio: String? = null,
    val isVerifiedSeller: Boolean = false,
    val isTopSeller: Boolean = false,
    val notificationPreferences: Map<String, Boolean>? = null,
    val itemsForSaleCount: Long = 0,
    val soldAuctionCount: Long = 0,
    val reviewCount: Long = 0,
    val averageRating: Double? = null,
)
