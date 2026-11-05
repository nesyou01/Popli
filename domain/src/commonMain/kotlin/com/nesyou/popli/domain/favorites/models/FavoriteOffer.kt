package com.nesyou.popli.domain.favorites.models

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.product.models.ProductVariant

data class FavoriteOffer(
    val id: Long,
    val isActive: Boolean,
    val availableQuantity: Long,
    val isInStock: Boolean,
    val canPurchase: Boolean,
    val variants: ImmutableList<ProductVariant>,
)
