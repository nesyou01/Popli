package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.local.entities.CartItemEntity
import com.nesyou.popli.domain.cart.models.CartAvailability
import com.nesyou.popli.domain.cart.models.CartItem
import kotlinx.serialization.json.Json

internal fun CartItem.toEntity(): CartItemEntity = CartItemEntity(
    variantId = variantId,
    offerId = offerId,
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    variantName = variantName,
    variantAttributes = Json.encodeToString(variantAttributes),
    quantity = quantity,
    unitPriceMinor = unitPriceMinor,
    lineTotalMinor = lineTotalMinor,
    currency = currency,
    availableStock = availableStock,
    availability = availability.value,
)

internal fun CartItemEntity.toDomain(): CartItem = CartItem(
    variantId = variantId,
    offerId = offerId,
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    variantName = variantName,
    variantAttributes = Json.decodeFromString<Map<String, String>>(variantAttributes),
    quantity = quantity,
    unitPriceMinor = unitPriceMinor,
    lineTotalMinor = unitPriceMinor * quantity,
    currency = currency,
    availableStock = availableStock,
    availability = when {
        availability == CartAvailability.OfferUnavailable.value -> CartAvailability.OfferUnavailable
        availableStock == 0 -> CartAvailability.OutOfStock
        quantity > availableStock -> CartAvailability.InsufficientStock
        else -> CartAvailability.Available
    },
)
