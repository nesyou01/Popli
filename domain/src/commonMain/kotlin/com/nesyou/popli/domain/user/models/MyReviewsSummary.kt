package com.nesyou.popli.domain.user.models

data class MyReviewsSummary(
    val total: Long,
    val averageRating: Double?,
    val positivePercentage: Double,
    val counts: MyReviewCounts,
)

data class MyReviewCounts(
    val all: Long,
    val positive: Long,
    val neutral: Long,
    val negative: Long,
)
