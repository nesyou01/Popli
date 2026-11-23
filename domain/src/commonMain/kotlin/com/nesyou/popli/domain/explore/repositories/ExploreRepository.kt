package com.nesyou.popli.domain.explore.repositories

import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.explore.models.ExploreSeller
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.models.Page

interface ExploreRepository {
    suspend fun getExplore(categoryId: String? = null): Explore

    suspend fun getNewArrivals(
        categoryId: String? = null,
        page: Int = 1,
        perPage: Int = 20,
    ): Page<HomeFeedItem>

    suspend fun getTopSellers(
        categoryId: String? = null,
        page: Int = 1,
        perPage: Int = 20,
    ): Page<ExploreSeller>
}
