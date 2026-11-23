package com.nesyou.popli.data.explore.responses

import com.nesyou.popli.data.home.responses.BannerResponse
import com.nesyou.popli.data.home.responses.HomeFeedCardResponse
import kotlinx.serialization.Serializable

@Serializable
data class ExploreResponse(
    val trendingAuctions: List<HomeFeedCardResponse>,
    val topSellers: List<ExploreSellerResponse>,
    val newArrivals: List<HomeFeedCardResponse>,
    val serverTime: String,
    val banners: List<BannerResponse>,
)

@Serializable
data class ExploreSellerResponse(
    val id: String,
    val username: String?,
    val avatarUrl: String?,
    val itemCount: Long,
)
