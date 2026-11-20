package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
internal data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: ProfileResponse,
)

