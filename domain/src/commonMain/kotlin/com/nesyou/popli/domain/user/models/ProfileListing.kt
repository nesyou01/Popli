package com.nesyou.popli.domain.user.models

data class ProfileListing(
    val id: Long,
    val productId: Long,
    val title: String,
    val imageUrl: String?,
    val currentBidMinor: Long,
    val currency: String,
    val status: String,
    val startsAt: String?,
    val endsAt: String?,
    val viewCount: Long,
    val favoriteCount: Long,
    val bidCount: Long,
    val isFavorited: Boolean,
    val myBidMinor: Long?,
    val bidStatus: String?,
    val seller: PublicUser,
)
