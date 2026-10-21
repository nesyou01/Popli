package com.nesyou.popli.data.user.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChangePasswordRequest(
    @SerialName("current_password")
    val currentPassword: String,
    @SerialName("password")
    val newPassword: String,
    @SerialName("password_confirmation")
    val passwordConfirmation: String,
)
