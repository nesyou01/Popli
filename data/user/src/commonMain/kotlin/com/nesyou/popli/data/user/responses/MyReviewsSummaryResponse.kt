package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MyReviewsSummaryResponse(
    @SerialName("total")
    val total: Long,
    @SerialName("average_rating")
    val averageRating: Double?,
    @SerialName("positive_percentage")
    val positivePercentage: Double,
    @SerialName("counts")
    val counts: MyReviewCountsResponse,
)

@Serializable
internal data class MyReviewCountsResponse(
    @SerialName("all")
    val all: Long,
    @SerialName("positive")
    val positive: Long,
    @SerialName("neutral")
    val neutral: Long,
    @SerialName("negative")
    val negative: Long,
)
