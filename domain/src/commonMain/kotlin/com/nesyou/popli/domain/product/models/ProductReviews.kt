package com.nesyou.popli.domain.product.models

data class ProductReviews(
    val scope: String,
    val count: Long,
    val rating: Double?,
)
