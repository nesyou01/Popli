package com.nesyou.popli.data.home.mappers

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.data.home.responses.HomeResponse
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.user.models.UserSummary

fun AuctionSummaryResponse.toDomain(): Auction = Auction(
    id = id,
    title = title,
    imageUrl = imageUrl,
    currentBidMinor = currentBidMinor,
    currency = currency,
    bidCount = bidCount,
    endsAt = requireNotNull(endsAt),
    isFavorited = isFavorited,
    seller = UserSummary(
        id = seller.id.toString(),
        name = seller.name,
        username = seller.username,
        avatarUrl = seller.avatarUrl,
    ),
)

internal fun CategoryResponse.toDomain(): Category = Category(
    id = id,
    name = name,
    slug = slug,
    iconUrl = iconUrl,
)

internal fun HomeResponse.toDomain(): Home = Home(
    banners = ImmutableList(banners.map { it.toDomain() }),
    popularAuctions = ImmutableList(popularAuctions.map { it.toDomain() }),
    endingSoon = ImmutableList(endingSoon.map { it.toDomain() }),
    serverTime = serverTime,
)
