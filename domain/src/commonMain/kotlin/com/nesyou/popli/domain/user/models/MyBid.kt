package com.nesyou.popli.domain.user.models

data class MyBid(
    val auctionId: String,
    val productId: String,
    val title: String,
    val imageUrl: String?,
    val auctionStatus: String,
    val bidStatus: String,
    val currentBidMinor: Long,
    val myBidMinor: Long,
    val bidCount: Long,
    val currency: String,
    val startsAt: String,
    val endsAt: String,
    val isFavorited: Boolean,
    val seller: UserSummary,
)
