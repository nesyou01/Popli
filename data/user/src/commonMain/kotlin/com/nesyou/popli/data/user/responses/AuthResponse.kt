package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
internal data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    @SerialName("user")
    val profile: ProfileResponse,
)

