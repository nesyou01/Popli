package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductImageResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("url")
    val url: String,
    @SerialName("sort_order")
    val sortOrder: Int,
)
