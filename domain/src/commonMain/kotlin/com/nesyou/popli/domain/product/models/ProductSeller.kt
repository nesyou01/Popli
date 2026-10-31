package com.nesyou.popli.domain.product.models

data class ProductSeller(
    val id: Long,
    val name: String,
    val username: String?,
    val avatarUrl: String?,
    val isVerified: Boolean,
    val rating: Double?,
    val reviewCount: Long,
    val createdAt: String,
)
