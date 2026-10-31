package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuctionDetailsResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("product_id")
    val productId: Long,
    @SerialName("category_id")
    val categoryId: Long,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String,
    @SerialName("condition")
    val condition: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("images")
    val images: List<ProductImageResponse>,
    @SerialName("current_bid_minor")
    val currentBidMinor: Long,
    @SerialName("starting_price_minor")
    val startingPriceMinor: Long,
    @SerialName("minimum_increment_minor")
    val minimumIncrementMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("status")
    val status: String,
    @SerialName("starts_at")
    val startsAt: String,
    @SerialName("ends_at")
    val endsAt: String,
    @SerialName("view_count")
    val viewCount: Long,
    @SerialName("favorite_count")
    val favoriteCount: Long,
    @SerialName("bid_count")
    val bidCount: Long,
    @SerialName("questions_count")
    val questionsCount: Long,
    @SerialName("is_favorited")
    val isFavorited: Boolean,
    @SerialName("my_bid_minor")
    val myBidMinor: Long?,
    @SerialName("bid_status")
    val bidStatus: String?,
    @SerialName("seller")
    val seller: ProductSellerResponse,
    @SerialName("bidding_activity")
    val biddingActivity: List<AuctionBidResponse>,
    @SerialName("attributes")
    val attributes: Map<String, String> = emptyMap(),
    @SerialName("item_details")
    val itemDetails: List<ItemDetailResponse> = emptyList(),
)
