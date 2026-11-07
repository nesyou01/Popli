package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.core.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuctionBidResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("amount_minor")
    val amountMinor: Long,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("bidder")
    val bidder: PublicUserResponse,
)
