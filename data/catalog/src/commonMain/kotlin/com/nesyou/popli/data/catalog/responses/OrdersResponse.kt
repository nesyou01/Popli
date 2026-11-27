package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class OrdersResponse(
    val success: Boolean,
    val data: List<OrderResponse>,
    val meta: OrdersMetaResponse,
)

@Serializable
internal data class OrdersMetaResponse(
    val page: Int,
    val perPage: Int,
    val total: Long,
    val counts: OrderCountsResponse,
)
