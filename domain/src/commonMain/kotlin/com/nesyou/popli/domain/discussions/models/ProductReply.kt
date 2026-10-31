package com.nesyou.popli.domain.discussions.models

import com.nesyou.popli.domain.user.models.PublicUser

data class ProductReply(
    val id: Long,
    val questionId: Long,
    val body: String,
    val createdAt: String,
    val user: PublicUser,
    val isSeller: Boolean,
    val canDelete: Boolean,
)
