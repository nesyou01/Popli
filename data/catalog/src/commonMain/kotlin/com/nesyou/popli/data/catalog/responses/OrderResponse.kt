package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.core.responses.UserSummaryResponse
import kotlinx.serialization.Serializable

@Serializable
internal data class OrderResponse(
    val id: String,
    val status: String,
    val amountMinor: Long?,
    val currency: String?,
    val quantity: Int,
    val estimatedDelivery: DeliveryEstimateResponse?,
    val deliveredAt: String?,
    val product: OrderProductResponse,
    val seller: UserSummaryResponse,
    val hasReview: Boolean,
)

@Serializable
internal data class OrderProductResponse(
    val id: String,
    val title: String,
    val imageUrl: String?,
)
