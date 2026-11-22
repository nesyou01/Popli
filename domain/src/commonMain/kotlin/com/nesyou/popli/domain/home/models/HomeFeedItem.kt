package com.nesyou.popli.domain.home.models

data class HomeFeedItem(
    val productId: String,
    val sellingMethod: String,
    val auctionId: String?,
    val offerId: String?,
    val title: String,
    val imageUrl: String?,
    val priceMinor: Long,
    val currency: String,
    val bidCount: Long?,
    val endsAt: String?,
    val isFavorited: Boolean,
    val seller: HomeFeedSeller,
)

data class HomeFeedSeller(
    val id: String,
    val username: String?,
    val avatarUrl: String?,
)
