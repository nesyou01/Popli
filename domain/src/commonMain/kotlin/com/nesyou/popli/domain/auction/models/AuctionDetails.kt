package com.nesyou.popli.domain.auction.models

import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.catalog.models.ProductImage
import com.nesyou.popli.domain.catalog.models.ProductSeller
import com.nesyou.popli.domain.models.ImmutableList

data class AuctionDetails(
    val id: Long,
    val productId: Long,
    val categoryId: Long,
    val title: String,
    val description: String,
    val condition: ProductCondition,
    val imageUrl: String?,
    val images: ImmutableList<ProductImage>,
    val currentBidMinor: Long,
    val startingPriceMinor: Long,
    val minimumIncrementMinor: Long,
    val currency: String,
    val status: String,
    val startsAt: String,
    val endsAt: String,
    val viewCount: Long,
    val favoriteCount: Long,
    val bidCount: Long,
    val questionsCount: Long,
    val isFavorited: Boolean,
    val myBidMinor: Long?,
    val bidStatus: String?,
    val seller: ProductSeller,
    val biddingActivity: ImmutableList<AuctionBid>,
    val attributes: Map<String, String> = emptyMap(),
    val itemDetails: ImmutableList<ItemDetail> = ImmutableList(),
)
