package com.nesyou.popli.data.reels.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class UpdateReelRequest(
    @SerialName("auction_id") val auctionId: Long? = null,
    val caption: String? = null,
    val hashtags: List<String>? = null,
)
@Serializable
internal data class ReelCommentRequest(
    val body: String,
)
@Serializable
internal data class ReelReportRequest(
    val reason: String,
    val details: String? = null,
)
