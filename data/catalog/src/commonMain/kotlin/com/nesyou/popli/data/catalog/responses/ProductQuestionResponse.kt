package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.user.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductQuestionResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("product_id")
    val productId: Long,
    @SerialName("replies_count")
    val repliesCount: Long = 0,
    @SerialName("body")
    val body: String,
    @SerialName("created_at")
    val createdAt: String?,
    @SerialName("user")
    val user: PublicUserResponse,
    @SerialName("is_seller")
    val isSeller: Boolean,
    @SerialName("can_delete")
    val canDelete: Boolean,
)
