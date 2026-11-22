package com.nesyou.popli.domain.home.repositories

import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page

interface HomeRepository {

    suspend fun getCategories(): ImmutableList<Category>

    suspend fun getCategories(page: Int, perPage: Int): Page<Category>

    suspend fun getAuctions(
        feed: AuctionFeed,
        categoryId: String? = null,
        filters: AuctionFilters = AuctionFilters(),
        page: Int,
        perPage: Int,
    ): Page<Auction>

    suspend fun getHomeFeed(page: Int, perPage: Int): Page<HomeFeedItem>

    suspend fun getHome(categoryId: String? = null): Home

}
