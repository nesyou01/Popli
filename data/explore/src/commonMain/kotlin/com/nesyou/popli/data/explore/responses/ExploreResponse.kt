package com.nesyou.popli.data.explore.responses

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.home.responses.BannerResponse
import com.nesyou.popli.data.home.responses.SellerResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExploreResponse(
    @SerialName("trending_auctions")
    val trendingAuctions: List<AuctionSummaryResponse>,
    @SerialName("top_sellers")
    val topSellers: List<SellerResponse>,
    @SerialName("new_arrivals")
    val newArrivals: List<AuctionSummaryResponse>,
    @SerialName("unread_notification_count")
    val unreadNotificationCount: Long,
    @SerialName("cart_item_count")
    val cartItemCount: Long,
    @SerialName("server_time")
    val serverTime: String?,
    val banners: List<BannerResponse> = emptyList(),
)
