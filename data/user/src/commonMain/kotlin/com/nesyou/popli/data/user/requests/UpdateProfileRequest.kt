package com.nesyou.popli.data.user.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileRequest(
    @SerialName("name")
    val name: String? = null,
    @SerialName("username")
    val username: String? = null,
    @SerialName("phone_number")
    val phoneNumber: String? = null,
    @SerialName("bio")
    val bio: String? = null,
    @SerialName("email")
    val email: String? = null,
)
