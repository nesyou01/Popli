package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeFeedCardResponse(
    @SerialName("productId")
    val productId: String,
    @SerialName("sellingMethod")
    val sellingMethod: String,
    @SerialName("auctionId")
    val auctionId: String?,
    @SerialName("offerId")
    val offerId: String?,
    @SerialName("title")
    val title: String,
    @SerialName("imageUrl")
    val imageUrl: String?,
    @SerialName("priceMinor")
    val priceMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("bidCount")
    val bidCount: Long?,
    @SerialName("endsAt")
    val endsAt: String?,
    @SerialName("isFavorited")
    val isFavorited: Boolean,
    @SerialName("seller")
    val seller: HomeFeedSellerResponse,
)

@Serializable
data class HomeFeedSellerResponse(
    val id: String,
    val username: String?,
    val avatarUrl: String?,
)
