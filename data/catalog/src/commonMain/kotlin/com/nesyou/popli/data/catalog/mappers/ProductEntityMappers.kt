package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.local.entities.ProductEntity
import com.nesyou.popli.domain.product.models.ProductDetails

internal fun ProductDetails.toEntity(cachedAt: Long): ProductEntity = ProductEntity(
    id = id,
    categoryId = categoryId,
    title = title,
    imageUrl = imageUrl,
    condition = condition.value,
    offerId = offer?.id,
    priceMinor = offer?.priceMinor,
    currency = offer?.currency,
    cachedAt = cachedAt,
)
