package com.nesyou.popli.domain.auction.models

import com.nesyou.popli.domain.user.models.PublicUser

data class AuctionBid(
    val id: Long,
    val amountMinor: Long,
    val createdAt: String,
    val bidder: PublicUser,
)
