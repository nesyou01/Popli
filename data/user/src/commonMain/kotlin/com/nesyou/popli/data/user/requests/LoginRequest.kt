package com.nesyou.popli.data.user.requests

import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

