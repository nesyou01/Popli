package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.user.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductReplyResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("question_id")
    val questionId: Long,
    @SerialName("body")
    val body: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("user")
    val user: PublicUserResponse,
    @SerialName("is_seller")
    val isSeller: Boolean,
    @SerialName("can_delete")
    val canDelete: Boolean,
)
