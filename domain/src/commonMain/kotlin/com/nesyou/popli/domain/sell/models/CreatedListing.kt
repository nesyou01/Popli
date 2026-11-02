package com.nesyou.popli.domain.sell.models

enum class SellingMethod {
    Auction,
    FixedPrice,
}

/** Common creation receipt for auction and fixed-price listings. */
data class CreatedListing(
    val id: Long,
    val productId: Long,
    val sellingMethod: SellingMethod,
    val status: String,
)
