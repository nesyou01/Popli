package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.user.responses.MyReviewResponse
import com.nesyou.popli.data.user.responses.MyReviewsSummaryResponse
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewCounts
import com.nesyou.popli.domain.user.models.MyReviewProduct
import com.nesyou.popli.domain.user.models.MyReviewsSummary

internal fun MyReviewResponse.toDomain(): MyReview = MyReview(
    id = id,
    rating = rating,
    comment = comment,
    createdAt = createdAt,
    updatedAt = updatedAt,
    reviewer = reviewer.toDomain(),
    orderId = orderId,
    product = MyReviewProduct(id = product.id, title = product.title, imageUrl = product.imageUrl),
    seller = seller.toDomain(),
)

internal fun MyReviewsSummaryResponse.toDomain(): MyReviewsSummary = MyReviewsSummary(
    total = total,
    averageRating = averageRating,
    positivePercentage = positivePercentage,
    counts = MyReviewCounts(
        all = total,
        positive = counts.positive,
        neutral = counts.neutral,
        negative = counts.negative,
    ),
)
