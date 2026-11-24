package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class ReviewResponse(
    val id: String,
    val rating: Int,
    val comment: String?,
    val createdAt: String,
    val updatedAt: String,
    val reviewer: ReviewUserResponse,
)

@Serializable
internal data class ReviewUserResponse(
    val id: String,
    val name: String?,
    val username: String?,
    val avatarUrl: String?,
)
