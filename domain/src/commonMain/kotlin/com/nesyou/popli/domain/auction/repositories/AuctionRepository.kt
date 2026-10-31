package com.nesyou.popli.domain.auction.repositories

import com.nesyou.popli.domain.auction.models.AuctionDetails

interface AuctionRepository {
    suspend fun getAuction(auctionId: Long): AuctionDetails

    suspend fun setFavorite(auctionId: Long, isFavorite: Boolean)

    suspend fun recordView(auctionId: Long)
}
