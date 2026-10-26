package com.nesyou.popli.data.auction.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ItemDetailResponse(
    @SerialName("key")
    val key: String,
    @SerialName("label")
    val label: String,
    @SerialName("value")
    val value: String,
)
