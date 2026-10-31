package com.nesyou.popli.domain.discussions.models

import com.nesyou.popli.domain.user.models.PublicUser

data class ProductQuestion(
    val id: Long,
    val productId: Long,
    val repliesCount: Long,
    val body: String,
    val createdAt: String?,
    val user: PublicUser,
    val isSeller: Boolean,
    val canDelete: Boolean,
)
