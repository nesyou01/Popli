package com.nesyou.popli.data.reels.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReelCommentResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("body")
    val body: String,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("user")
    val user: ReelCommentUserResponse,
    @SerialName("can_delete")
    val canDelete: Boolean,
)
