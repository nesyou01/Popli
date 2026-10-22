package com.nesyou.popli.domain.reels.models

data class ReelListing(
    val id: Long,
    val productId: Long,
    val title: String,
    val imageUrl: String? = null,
    val currentBidMinor: Long,
    val currency: String,
    val status: String,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val isAvailable: String,
)
