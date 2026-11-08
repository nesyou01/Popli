package com.nesyou.popli.domain.explore.models

import com.nesyou.popli.domain.banners.models.Banner
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.ImmutableList

data class Explore(
    val trendingAuctions: ImmutableList<Auction>,
    val categories: ImmutableList<Category>,
    val topSellers: ImmutableList<Seller>,
    val newArrivals: ImmutableList<Auction>,
    val unreadNotificationCount: Long,
    val cartItemCount: Long,
    val serverTime: String?,
    val banners: ImmutableList<Banner> = ImmutableList(),
)
