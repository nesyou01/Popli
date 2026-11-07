package com.nesyou.popli.data.user.responses

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class BidsResponse(
    @SerialName("data")
    val data: List<AuctionSummaryResponse>,
    @SerialName("meta")
    val meta: BidsMetaResponse,
)

@Serializable
internal data class BidsMetaResponse(
    @SerialName("current_page")
    val currentPage: Int,
    @SerialName("last_page")
    val lastPage: Int,
    @SerialName("per_page")
    val perPage: Int,
    @SerialName("total")
    val total: Long,
    @SerialName("counts")
    val counts: BidCountsResponse,
)

@Serializable
internal data class BidCountsResponse(
    @SerialName("all")
    val all: Long,
    @SerialName("active")
    val active: Long,
    @SerialName("ended")
    val ended: Long,
)
