package com.nesyou.popli.data.auction.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuctionImageResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("url")
    val url: String,
    @SerialName("sort_order")
    val sortOrder: Int,
)
