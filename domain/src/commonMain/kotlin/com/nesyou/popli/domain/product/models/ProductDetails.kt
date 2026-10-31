package com.nesyou.popli.domain.product.models

import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.catalog.models.ProductImage
import com.nesyou.popli.domain.catalog.models.ProductSeller
import com.nesyou.popli.domain.models.ImmutableList

data class ProductDetails(
    val id: Long,
    val categoryId: Long,
    val title: String,
    val description: String,
    val condition: ProductCondition,
    val conditionLabel: String,
    val attributes: Map<String, String>,
    val imageUrl: String?,
    val images: ImmutableList<ProductImage>,
    val offer: ProductOffer?,
    val seller: ProductSeller,
    val reviews: ProductReviews,
    val questionsCount: Long,
    val shipping: ProductShipping,
    val authenticity: ProductAuthenticity,
    val isFavorited: Boolean?,
    val favoritesSupported: Boolean,
)
