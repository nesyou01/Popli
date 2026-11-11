package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("roles")
    val roles: List<String>,
    @SerialName("capabilities")
    val capabilities: UserCapabilitiesResponse,
    @SerialName("phone_number")
    val phoneNumber: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("email_verified_at")
    val emailVerifiedAt: String? = null,
)
