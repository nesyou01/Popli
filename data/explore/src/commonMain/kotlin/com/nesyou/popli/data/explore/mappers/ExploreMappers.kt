package com.nesyou.popli.data.explore.mappers

import com.nesyou.popli.data.explore.responses.ExploreResponse
import com.nesyou.popli.data.explore.responses.ExploreSellerResponse
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.explore.models.ExploreSeller
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.ImmutableList

internal fun ExploreResponse.toDomain(categories: List<Category>): Explore = Explore(
    banners = ImmutableList(banners.map { it.toDomain() }),
    trendingAuctions = ImmutableList(trendingAuctions.map { it.toDomain() }),
    categories = ImmutableList(categories),
    topSellers = ImmutableList(topSellers.map { it.toDomain() }),
    newArrivals = ImmutableList(newArrivals.map { it.toDomain() }),
    serverTime = serverTime,
)

internal fun ExploreSellerResponse.toDomain(): ExploreSeller = ExploreSeller(
    id = id,
    username = username,
    avatarUrl = avatarUrl,
    itemCount = itemCount,
)

