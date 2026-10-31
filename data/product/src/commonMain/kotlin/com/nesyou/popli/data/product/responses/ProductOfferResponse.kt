package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductOfferResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("price_minor")
    val priceMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("is_active")
    val isActive: Boolean,
    @SerialName("available_quantity")
    val availableQuantity: Long,
    @SerialName("is_in_stock")
    val isInStock: Boolean,
    @SerialName("can_purchase")
    val canPurchase: Boolean,
    @SerialName("variants")
    val variants: List<ProductVariantResponse>,
)
