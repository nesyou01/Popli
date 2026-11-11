package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdatedProfileResponse(
    @SerialName("user")
    val user: UserResponse,
    @SerialName("profile")
    val profile: ProfileResponse,
)
