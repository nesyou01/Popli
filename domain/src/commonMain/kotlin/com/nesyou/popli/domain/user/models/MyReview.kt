package com.nesyou.popli.domain.user.models

data class MyReview(
    val id: String,
    val rating: Int,
    val comment: String?,
    val createdAt: String,
    val updatedAt: String,
    val reviewer: ReviewUser,
    val orderId: String,
    val product: MyReviewProduct,
    val seller: ReviewUser,
)

data class MyReviewProduct(
    val id: String,
    val title: String,
    val imageUrl: String?,
)

data class ReviewUser(
    val id: String,
    val name: String?,
    val username: String?,
    val avatarUrl: String?,
)
