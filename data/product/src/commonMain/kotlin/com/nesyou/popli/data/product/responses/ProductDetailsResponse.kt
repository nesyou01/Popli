package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductDetailsResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("category_id")
    val categoryId: Long,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String,
    @SerialName("condition")
    val condition: String,
    @SerialName("condition_label")
    val conditionLabel: String,
    @SerialName("attributes")
    val attributes: Map<String, String>,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("images")
    val images: List<ProductImageResponse>,
    @SerialName("offer")
    val offer: ProductOfferResponse?,
    @SerialName("seller")
    val seller: ProductSellerResponse,
    @SerialName("reviews")
    val reviews: ProductReviewsResponse,
    @SerialName("questions_count")
    val questionsCount: Long,
    @SerialName("shipping")
    val shipping: ProductShippingResponse,
    @SerialName("authenticity")
    val authenticity: ProductAuthenticityResponse,
    @SerialName("is_favorited")
    val isFavorited: Boolean?,
    @SerialName("favorites_supported")
    val favoritesSupported: Boolean,
)
