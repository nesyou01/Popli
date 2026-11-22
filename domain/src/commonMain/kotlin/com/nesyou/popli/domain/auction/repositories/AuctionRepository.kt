package com.nesyou.popli.domain.auction.repositories

import com.nesyou.popli.domain.auction.models.AuctionDetails

interface AuctionRepository {
    suspend fun getAuction(auctionId: String): AuctionDetails

    suspend fun setFavorite(auctionId: String, isFavorite: Boolean)

    suspend fun recordView(auctionId: String)
}
