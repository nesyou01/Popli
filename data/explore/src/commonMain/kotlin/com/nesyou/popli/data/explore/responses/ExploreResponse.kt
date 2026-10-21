package com.nesyou.popli.data.explore.responses

import com.nesyou.popli.data.home.responses.AuctionCardResponse
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.data.home.responses.SellerResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExploreResponse(
    @SerialName("trending_auctions")
    val trendingAuctions: List<AuctionCardResponse>,
    @SerialName("categories")
    val categories: List<CategoryResponse>,
    @SerialName("top_sellers")
    val topSellers: List<SellerResponse>,
    @SerialName("new_arrivals")
    val newArrivals: List<AuctionCardResponse>,
    @SerialName("unread_notification_count")
    val unreadNotificationCount: Long,
    @SerialName("cart_item_count")
    val cartItemCount: Long,
    @SerialName("server_time")
    val serverTime: String?,
)
