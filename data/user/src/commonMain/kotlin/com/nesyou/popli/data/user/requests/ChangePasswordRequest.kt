package com.nesyou.popli.data.user.requests


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChangePasswordRequest(
    @SerialName("currentPassword")
    val currentPassword: String = "",
    @SerialName("newPassword")
    val newPassword: String = "",
    @SerialName("passwordConfirmation")
    val passwordConfirmation: String = ""
)