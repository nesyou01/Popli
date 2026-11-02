package com.nesyou.popli.domain.sell.models

sealed interface ListingDelivery {
    data object LocalPickup : ListingDelivery

    /** Seller-handled shipping within Morocco (MA). */
    data class Shipping(
        val weightKg: Double,
        val lengthCm: Double,
        val widthCm: Double,
        val heightCm: Double,
    ) : ListingDelivery
}
