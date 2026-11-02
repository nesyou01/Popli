package com.nesyou.popli.domain.sell.models

import kotlin.time.Instant

sealed interface ListingPricing {
    data class Auction(
        val startingPriceMinor: Long,
        val minimumIncrementMinor: Long,
        val startsAt: Instant,
        val endsAt: Instant,
    ) : ListingPricing

    data class FixedPrice(val priceMinor: Long) : ListingPricing
}
