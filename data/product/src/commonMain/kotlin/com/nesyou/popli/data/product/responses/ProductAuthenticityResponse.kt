package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductAuthenticityResponse(
    @SerialName("is_verified")
    val isVerified: Boolean,
    @SerialName("verified_at")
    val verifiedAt: String?,
)
