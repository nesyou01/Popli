package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.responses.AuctionBidResponse
import com.nesyou.popli.data.catalog.responses.AuctionDetailsResponse
import com.nesyou.popli.domain.auction.models.AuctionBid
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.auction.models.ItemDetail
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.models.ImmutableList

internal fun AuctionDetailsResponse.toDomain(): AuctionDetails = AuctionDetails(
    id = id,
    productId = productId,
    categoryId = categoryId,
    title = title,
    description = description,
    condition = ProductCondition.entries.first { it.value == condition },
    imageUrl = imageUrl,
    images = ImmutableList(images.map { it.toDomain() }),
    currentBidMinor = currentBidMinor,
    startingPriceMinor = startingPriceMinor,
    minimumIncrementMinor = minimumIncrementMinor,
    currency = currency,
    status = status,
    startsAt = startsAt,
    endsAt = endsAt,
    viewCount = viewCount,
    favoriteCount = favoriteCount,
    bidCount = bidCount,
    questionsCount = questionsCount,
    isFavorited = isFavorited,
    myBidMinor = myBidMinor,
    bidStatus = bidStatus,
    seller = seller.toDomain(),
    biddingActivity = ImmutableList(biddingActivity.map { it.toDomain() }),
    attributes = attributes.toMap(),
    itemDetails = ImmutableList(itemDetails.map { detail ->
        ItemDetail(key = detail.key, label = detail.label, value = detail.value)
    }),
)

internal fun AuctionBidResponse.toDomain(): AuctionBid = AuctionBid(
    id = id,
    amountMinor = amountMinor,
    createdAt = createdAt,
    bidder = bidder.toDomain(),
)
