package com.nesyou.popli.domain.cart.models

data class CartItem(
    val variantId: Long,
    val offerId: Long,
    val productId: Long,
    val title: String,
    val imageUrl: String?,
    val variantName: String,
    val variantAttributes: Map<String, String>,
    val quantity: Int,
    val unitPriceMinor: Long,
    val lineTotalMinor: Long,
    val currency: String,
    val availableStock: Int,
    val availability: CartAvailability,
)

enum class CartAvailability(val value: String) {
    OfferUnavailable("offer_unavailable"),
    OutOfStock("out_of_stock"),
    InsufficientStock("insufficient_stock"),
    Available("available"),
}

