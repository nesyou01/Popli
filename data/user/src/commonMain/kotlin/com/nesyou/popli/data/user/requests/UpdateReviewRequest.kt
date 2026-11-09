package com.nesyou.popli.data.user.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class UpdateReviewRequest(
    @SerialName("rating")
    val rating: Int,
    @SerialName("comment")
    val comment: String?,
)
