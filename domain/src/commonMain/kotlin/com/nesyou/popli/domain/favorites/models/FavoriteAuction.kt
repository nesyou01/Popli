package com.nesyou.popli.domain.favorites.models

data class FavoriteAuction(
    val id: Long,
    val status: String,
    val startsAt: String?,
    val endsAt: String?,
    val currentBidMinor: Long,
    val bidCount: Long,
    val myBidMinor: Long?,
    val bidStatus: String?,
    val canBid: Boolean,
)
