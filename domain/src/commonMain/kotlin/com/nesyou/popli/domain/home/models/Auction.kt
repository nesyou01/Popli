package com.nesyou.popli.domain.home.models

import com.nesyou.popli.domain.user.models.UserSummary

data class Auction(
    val id: Long,
    val title: String,
    val imageUrl: String?,
    val currentBidMinor: Long,
    val currency: String,
    val bidCount: Long,
    val endsAt: String,
    val isFavorited: Boolean,
    val seller: UserSummary,
)
