package com.nesyou.popli.data.home.mappers

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.data.home.responses.HomeResponse
import com.nesyou.popli.data.home.responses.SellerResponse
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.ImmutableList

fun AuctionSummaryResponse.toDomain(): Auction = Auction(
    id = id,
    title = title,
    imageUrl = imageUrl,
    currentBidMinor = currentBidMinor,
    currency = currency,
    bidCount = bidCount,
    endsAt = requireNotNull(endsAt),
    isFavorited = isFavorited,
    seller = Seller(
        id = seller.id,
        username = seller.username.orEmpty(),
        avatarUrl = seller.avatarUrl.orEmpty(),
        itemCount = seller.itemCount,
    ),
)

fun CategoryResponse.toDomain(): Category = Category(
    id = id,
    name = name,
    slug = slug,
    icon = icon,
    iconUrl = iconUrl,
    attributes = attributes.sortedBy { it.sortOrder }.map {
        com.nesyou.popli.domain.home.models.CategoryAttribute(
            key = it.key, label = it.label, type = it.type,
            options = it.options, isRequired = it.isRequired,
        )
    },
)

internal fun HomeResponse.toDomain(): Home = Home(
    banners = ImmutableList(banners.map { it.toDomain() }),
    auctionsForYou = ImmutableList(auctionsForYou.map { it.toDomain() }),
    endingSoon = ImmutableList(endingSoon.map { it.toDomain() }),
)

fun SellerResponse.toDomain(): Seller = Seller(
    id = id,
    username = username,
    avatarUrl = avatarUrl,
    itemCount = itemCount,
)
