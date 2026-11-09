package com.nesyou.popli.domain.user.models

data class MyReview(
    val id: Long,
    val rating: Int,
    val comment: String?,
    val createdAt: String?,
    val reviewer: PublicUser,
    val orderId: Long,
    val product: MyReviewProduct,
    val seller: PublicUser,
)

data class MyReviewProduct(
    val id: Long,
    val title: String,
    val imageUrl: String?,
)
