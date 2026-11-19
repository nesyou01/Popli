package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val id: String,
    val email: String,
    val name: String? = null,
    val emailVerifiedAt: String? = null,
    val username: String? = null,
    val phoneNumber: String? = null,
    val bio: String? = null,
    val avatarPath: String? = null,
    val avatarUrl: String? = null,
    val sellerVerifiedAt: String? = null,
    val topSellerAt: String? = null,
    val notificationPreferences: Map<String, Boolean>? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
