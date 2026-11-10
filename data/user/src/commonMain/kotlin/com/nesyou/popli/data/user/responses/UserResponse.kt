package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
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
    @SerialName("phone_number")
    val phoneNumber: String? = null,
    @SerialName("bio")
    val bio: String? = null,
)
