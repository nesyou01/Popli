package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class MyReviewResponse(
    val id: String,
    val rating: Int,
    val comment: String?,
    val createdAt: String,
    val updatedAt: String,
    val reviewer: ReviewUserResponse,
    val orderId: String,
    val product: MyReviewProductResponse,
    val seller: ReviewUserResponse,
)

@Serializable
internal data class MyReviewProductResponse(
    val id: String,
    val title: String,
    val imageUrl: String?,
)
