package com.nesyou.popli.data.user.responses

import com.nesyou.popli.data.core.responses.UserSummaryResponse
import kotlinx.serialization.Serializable

@Serializable
internal data class BidsResponse(
    val success: Boolean,
    val data: List<MyBidResponse>,
    val meta: BidsMetaResponse,
)

@Serializable
internal data class BidsMetaResponse(
    val page: Int,
    val perPage: Int,
    val total: Long,
    val counts: BidCountsResponse,
)

@Serializable
internal data class BidCountsResponse(
    val all: Long,
    val active: Long,
    val ended: Long,
)

@Serializable
internal data class MyBidResponse(
    val auctionId: String,
    val productId: String,
    val title: String,
    val imageUrl: String?,
    val auctionStatus: String,
    val bidStatus: String,
    val currentBidMinor: Long,
    val myBidMinor: Long,
    val bidCount: Long,
    val currency: String,
    val startsAt: String,
    val endsAt: String,
    val isFavorited: Boolean,
    val seller: UserSummaryResponse,
)
