package com.nesyou.popli.data.home.mappers

import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.home.models.HomeFeedSeller

fun HomeFeedCardResponse.toDomain(): HomeFeedItem = HomeFeedItem(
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
    seller = HomeFeedSeller(
        id = seller.id,
        username = seller.username,
        avatarUrl = seller.avatarUrl,
    ),
)
