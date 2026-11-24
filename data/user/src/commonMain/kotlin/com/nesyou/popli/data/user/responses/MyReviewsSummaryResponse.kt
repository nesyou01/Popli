package com.nesyou.popli.data.user.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class MyReviewsSummaryResponse(
    val total: Long,
    val averageRating: Double?,
    val positivePercentage: Double,
    val counts: MyReviewCountsResponse,
)

@Serializable
internal data class MyReviewCountsResponse(
    val positive: Long,
    val neutral: Long,
    val negative: Long,
)
