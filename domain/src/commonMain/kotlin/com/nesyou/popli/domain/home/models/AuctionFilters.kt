package com.nesyou.popli.domain.home.models

data class AuctionFilters(
    val search: String? = null,
    val minimumPriceMinor: Long? = null,
    val maximumPriceMinor: Long? = null,
    val condition: String? = null,
    val endingInMinutes: Int? = null,
    val sort: String? = null,
)
