package com.nesyou.popli.domain.home.models

data class LiveShowCard(
    val id: Long,
    val title: String,
    val thumbnailUrl: String,
    val status: String,
    val viewerCount: Long,
    val seller: Seller,
    val activeAuction: AuctionCard? = null,
)
