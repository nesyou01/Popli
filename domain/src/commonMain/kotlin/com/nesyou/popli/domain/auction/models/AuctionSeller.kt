package com.nesyou.popli.domain.auction.models

data class AuctionSeller(
    val id: Long,
    val name: String,
    val username: String?,
    val avatarUrl: String?,
    val isVerified: Boolean,
    val rating: Double?,
    val reviewCount: Long,
    val createdAt: String,
)
