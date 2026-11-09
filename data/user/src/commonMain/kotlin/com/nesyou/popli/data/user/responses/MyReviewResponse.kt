package com.nesyou.popli.data.user.responses

import com.nesyou.popli.data.core.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MyReviewResponse(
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
    @SerialName("order_id")
    val orderId: Long,
    @SerialName("product")
    val product: MyReviewProductResponse,
    @SerialName("seller")
    val seller: PublicUserResponse,
)

@Serializable
internal data class MyReviewProductResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String?,
)

@Serializable
internal data class UpdatedMyReviewResponse(
    @SerialName("review")
    val review: MyReviewResponse,
)
