package com.nesyou.popli.domain.user.models

data class Profile(
    val user: User,
    val isVerified: Boolean,
    val isTopSeller: Boolean,
    val rating: Double?,
    val reviewCount: Long,
    val itemsForSaleCount: Long,
    val itemsSoldCount: Long,
    val followersCount: Long,
    val followingCount: Long,
)
