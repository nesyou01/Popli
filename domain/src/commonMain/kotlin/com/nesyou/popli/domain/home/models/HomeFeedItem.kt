package com.nesyou.popli.domain.home.models

data class HomeFeedItem(
    val id: Long,
    val productId: Long,
    val sellingMethod: String,
    val auctionId: Long?,
    val offerId: Long?,
    val title: String,
    val imageUrl: String?,
    val priceMinor: Long,
    val currency: String,
    val bidCount: Long?,
    val endsAt: String?,
    val isFavorited: Boolean,
    val seller: Seller,
)
