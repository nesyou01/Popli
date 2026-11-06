package com.nesyou.popli.data.catalog.requests

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncCartRequest(
    @SerialName("operation_id") val operationId: String,
    val items: List<CartChangeRequest>,
)

@Serializable
data class CartChangeRequest(
    @SerialName("variant_id") val variantId: Long,
    val quantity: Int,
)
