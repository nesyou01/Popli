package com.nesyou.popli.domain.user.models

data class Review(
    val id: Long,
    val rating: Int,
    val comment: String?,
    val createdAt: String?,
    val reviewer: PublicUser,
)
