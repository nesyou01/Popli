package com.nesyou.popli.data.user.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//
// Created by Youness Lagmah on 9/11/26.
//

@Serializable
data class RegisterRequest(
    @SerialName("email")
    val email: String,
    @SerialName("name")
    val name: String,
    @SerialName("password")
    val password: String,
    @SerialName("password_confirmation")
    val passwordConfirmation: String
)
