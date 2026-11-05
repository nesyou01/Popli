package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FavoriteCountsResponse(
    @SerialName("all")
    val all: Long,
    @SerialName("auctions")
    val auctions: Long,
    @SerialName("products")
    val products: Long,
)
