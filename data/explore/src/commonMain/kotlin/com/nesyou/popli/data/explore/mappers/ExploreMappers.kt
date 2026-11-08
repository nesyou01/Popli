package com.nesyou.popli.data.explore.mappers

import com.nesyou.popli.data.explore.responses.ExploreResponse
import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.models.ImmutableList

internal fun ExploreResponse.toDomain(categories: List<CategoryResponse>): Explore = Explore(
    banners = ImmutableList(banners.map { it.toDomain() }),
    trendingAuctions = ImmutableList(trendingAuctions.map { it.toDomain() }),
    categories = ImmutableList(categories.map { it.toDomain() }),
    topSellers = ImmutableList(topSellers.map { it.toDomain() }),
    newArrivals = ImmutableList(newArrivals.map { it.toDomain() }),
    unreadNotificationCount = unreadNotificationCount,
    cartItemCount = cartItemCount,
    serverTime = serverTime,
)

