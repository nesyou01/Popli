package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductReviewsResponse(
    @SerialName("scope")
    val scope: String,
    @SerialName("count")
    val count: Long,
    @SerialName("rating")
    val rating: Double?,
)
