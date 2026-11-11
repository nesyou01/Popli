package com.nesyou.popli.data.user.local.models

import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import kotlinx.serialization.Serializable

@Serializable
data class UserSession(
    val token: String? = null,
    val profile: ProfileOverviewResponse? = null
)
