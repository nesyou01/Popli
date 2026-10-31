package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductVariantResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("attributes")
    val attributes: Map<String, String>,
    @SerialName("available_quantity")
    val availableQuantity: Long,
    @SerialName("is_available")
    val isAvailable: Boolean,
)
