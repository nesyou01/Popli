package com.nesyou.popli.domain.user.models

data class Review(
    val id: String,
    val rating: Int,
    val comment: String?,
    val createdAt: String,
    val updatedAt: String,
    val reviewer: ReviewUser,
)
