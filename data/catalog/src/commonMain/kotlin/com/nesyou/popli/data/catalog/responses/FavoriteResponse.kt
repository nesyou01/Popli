package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.user.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FavoriteResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("type")
    val type: String,
    @SerialName("product_id")
    val productId: Long,
    @SerialName("selling_method")
    val sellingMethod: String,
    @SerialName("saved_at")
    val savedAt: String?,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("condition")
    val condition: String,
    @SerialName("condition_label")
    val conditionLabel: String,
    @SerialName("attributes")
    val attributes: Map<String, String>,
    @SerialName("is_favorited")
    val isFavorited: Boolean,
    @SerialName("price_minor")
    val priceMinor: Long?,
    @SerialName("currency")
    val currency: String?,
    @SerialName("can_view")
    val canView: Boolean,
    @SerialName("is_ending_soon")
    val isEndingSoon: Boolean,
    @SerialName("auction")
    val auction: FavoriteAuctionResponse?,
    @SerialName("offer")
    val offer: FavoriteOfferResponse?,
    @SerialName("seller")
    val seller: PublicUserResponse,
)
