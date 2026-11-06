package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeFeedCardResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("product_id")
    val productId: Long,
    @SerialName("selling_method")
    val sellingMethod: String,
    @SerialName("auction_id")
    val auctionId: Long?,
    @SerialName("offer_id")
    val offerId: Long?,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("price_minor")
    val priceMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("bid_count")
    val bidCount: Long?,
    @SerialName("ends_at")
    val endsAt: String?,
    @SerialName("is_favorited")
    val isFavorited: Boolean,
    @SerialName("seller")
    val seller: SellerResponse,
)
