package com.nesyou.popli.data.home.mappers

import com.nesyou.popli.data.home.responses.AuctionCardResponse
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.data.home.responses.HomeResponse
import com.nesyou.popli.data.home.responses.LiveShowCardResponse
import com.nesyou.popli.data.home.responses.SellerResponse
import com.nesyou.popli.domain.home.models.AuctionCard
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.models.LiveShowCard
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.ImmutableList

internal fun AuctionCardResponse.toDomain(): AuctionCard = AuctionCard(
    id = id,
    title = title,
    imageUrl = imageUrl,
    currentBidMinor = currentBidMinor,
    currency = currency,
    bidCount = bidCount,
    endsAt = endsAt,
    isFavorited = isFavorited,
    seller = seller.toDomain(),
)

internal fun CategoryResponse.toDomain(): Category = Category(
    id = id,
    name = name,
    slug = slug,
    icon = icon,
)

internal fun HomeResponse.toDomain(): Home = Home(
    categories = ImmutableList(categories.map { it.toDomain() }),
    liveNow = ImmutableList(liveNow.map { it.toDomain() }),
    auctionsForYou = ImmutableList(auctionsForYou.map { it.toDomain() }),
    endingSoon = ImmutableList(endingSoon.map { it.toDomain() }),
    recommendedLiveShows = ImmutableList(recommendedLiveShows.map { it.toDomain() }),
)

internal fun LiveShowCardResponse.toDomain(): LiveShowCard = LiveShowCard(
    id = id,
    title = title,
    thumbnailUrl = thumbnailUrl,
    status = status,
    viewerCount = viewerCount,
    seller = seller.toDomain(),
    activeAuction = activeAuction?.toDomain(),
)

internal fun SellerResponse.toDomain(): Seller = Seller(
    id = id,
    username = username,
    avatarUrl = avatarUrl,
)
