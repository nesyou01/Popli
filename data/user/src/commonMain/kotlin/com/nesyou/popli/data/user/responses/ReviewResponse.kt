package com.nesyou.popli.data.user.responses

import com.nesyou.popli.data.core.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("rating")
    val rating: Int,
    @SerialName("comment")
    val comment: String?,
    @SerialName("created_at")
    val createdAt: String?,
    @SerialName("reviewer")
    val reviewer: PublicUserResponse,
)
