package com.nesyou.popli.data.user.local.models

import com.nesyou.popli.data.user.responses.ProfileResponse
import kotlinx.serialization.Serializable

@Serializable
data class UserSession(
    val token: String? = null,
    val profile: ProfileResponse? = null,
    val refreshToken: String? = null,
    val sessionId: String? = null,
)
