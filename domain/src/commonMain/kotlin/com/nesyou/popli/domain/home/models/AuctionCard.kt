package com.nesyou.popli.domain.home.models

data class AuctionCard(
    val id: Long,
    val title: String,
    val imageUrl: String?,
    val currentBidMinor: Long,
    val currency: String,
    val bidCount: Long,
    val endsAt: String,
    val isFavorited: Boolean,
    val seller: Seller,
)
