package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductImageResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("url")
    val url: String,
    @SerialName("sort_order")
    val sortOrder: Int,
)
