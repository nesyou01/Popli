package com.nesyou.popli.domain.explore.models

import com.nesyou.popli.domain.banners.models.Banner
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.models.ImmutableList

data class Explore(
    val trendingAuctions: ImmutableList<HomeFeedItem>,
    val categories: ImmutableList<Category>,
    val topSellers: ImmutableList<ExploreSeller>,
    val newArrivals: ImmutableList<HomeFeedItem>,
    val serverTime: String,
    val banners: ImmutableList<Banner>,
)

data class ExploreSeller(
    val id: String,
    val username: String?,
    val avatarUrl: String?,
    val itemCount: Long,
)
