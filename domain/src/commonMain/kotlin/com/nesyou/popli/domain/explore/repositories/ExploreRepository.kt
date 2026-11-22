package com.nesyou.popli.domain.explore.repositories

import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.Page

interface ExploreRepository {

    suspend fun getExplore(categoryId: String? = null, page: Int = 1): Explore

    suspend fun getCategories(categoryId: String? = null, page: Int = 1): Page<Category>

    suspend fun getNewArrivals(categoryId: String? = null, page: Int = 1): Page<Auction>

    suspend fun getTopSellers(categoryId: String? = null, page: Int = 1): Page<Seller>

}
