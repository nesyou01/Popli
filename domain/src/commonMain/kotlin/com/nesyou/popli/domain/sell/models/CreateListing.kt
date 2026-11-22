package com.nesyou.popli.domain.sell.models

import com.nesyou.popli.domain.catalog.models.ProductCondition

/** Amounts are in MAD minor units. Category attributes use their API keys. */
data class CreateListing(
    val categoryId: String,
    val title: String,
    val description: String,
    val condition: ProductCondition,
    val pricing: ListingPricing,
    val images: List<ListingMedia>,
    val delivery: ListingDelivery,
    val video: ListingMedia? = null,
    val attributes: Map<String, String> = emptyMap(),
)
