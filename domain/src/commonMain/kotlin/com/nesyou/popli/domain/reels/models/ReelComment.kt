package com.nesyou.popli.domain.reels.models

import com.nesyou.popli.domain.user.models.PublicUser

data class ReelComment(
    val id: Long,
    val body: String,
    val createdAt: String? = null,
    val user: PublicUser,
    val canDelete: Boolean,
)
