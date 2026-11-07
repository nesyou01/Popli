package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DeliveryEstimateResponse(
    @SerialName("from")
    val from: String,
    @SerialName("to")
    val to: String,
)
