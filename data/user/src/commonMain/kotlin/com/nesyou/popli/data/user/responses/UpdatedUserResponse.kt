package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdatedUserResponse(
    @SerialName("user")
    val user: UserResponse,
)
