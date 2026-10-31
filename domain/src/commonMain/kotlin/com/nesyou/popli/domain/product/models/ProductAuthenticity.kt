package com.nesyou.popli.domain.product.models

data class ProductAuthenticity(
    val isVerified: Boolean,
    val verifiedAt: String?,
)
