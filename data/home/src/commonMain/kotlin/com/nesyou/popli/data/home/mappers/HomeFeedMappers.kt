package com.nesyou.popli.data.home.mappers

import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import com.nesyou.popli.domain.home.models.HomeFeedItem

fun HomeFeedCardResponse.toDomain(): HomeFeedItem = HomeFeedItem(
    id = id,
    productId = productId,
    sellingMethod = sellingMethod,
    auctionId = auctionId,
    offerId = offerId,
    title = title,
    imageUrl = imageUrl,
    priceMinor = priceMinor,
    currency = currency,
    bidCount = bidCount,
    endsAt = endsAt,
    isFavorited = isFavorited,
    seller = seller.toDomain(),
)
