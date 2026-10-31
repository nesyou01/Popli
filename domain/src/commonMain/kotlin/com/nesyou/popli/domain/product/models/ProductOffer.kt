package com.nesyou.popli.domain.product.models

import com.nesyou.popli.domain.models.ImmutableList

data class ProductOffer(
    val id: Long,
    val priceMinor: Long,
    val currency: String,
    val isActive: Boolean,
    val availableQuantity: Long,
    val isInStock: Boolean,
    val canPurchase: Boolean,
    val variants: ImmutableList<ProductVariant>,
)
