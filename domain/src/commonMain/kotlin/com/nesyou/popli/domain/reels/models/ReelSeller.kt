package com.nesyou.popli.domain.reels.models

data class ReelSeller(
    val id: Long,
    val name: String,
    val username: String? = null,
    val avatarUrl: String? = null,
    val isVerified: Boolean,
    val isFollowed: Boolean,
)
