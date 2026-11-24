package com.nesyou.popli.data.core.responses

import com.nesyou.popli.domain.user.models.UserSummary
import kotlinx.serialization.Serializable

@Serializable
data class UserSummaryResponse(
    val id: String,
    val name: String?,
    val username: String?,
    val avatarUrl: String?,
) {
    fun toDomain(): UserSummary = UserSummary(
        id = id,
        name = name,
        username = username,
        avatarUrl = avatarUrl,
    )
}
