package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
data class AuthResponse(
    @SerialName("token")
    val token: String,
    @SerialName("user")
    val user: UserResponse,
    @SerialName("profile")
    val profile: ProfileResponse,
)

