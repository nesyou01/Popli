package com.nesyou.popli.domain.product.models

data class ProductVariant(
    val id: Long,
    val name: String,
    val attributes: Map<String, String>,
    val availableQuantity: Long,
    val isAvailable: Boolean,
)
