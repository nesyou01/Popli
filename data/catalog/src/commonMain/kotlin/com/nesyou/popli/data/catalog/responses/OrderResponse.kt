package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.data.core.responses.PublicUserResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class OrderResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("order_number")
    val orderNumber: String,
    @SerialName("auction_id")
    val auctionId: Long,
    @SerialName("title")
    val title: String,
    @SerialName("image_url")
    val imageUrl: String?,
    @SerialName("attributes")
    val attributes: Map<String, String>,
    @SerialName("quantity")
    val quantity: Int,
    @SerialName("amount_minor")
    val amountMinor: Long,
    @SerialName("currency")
    val currency: String,
    @SerialName("status")
    val status: String,
    @SerialName("status_label")
    val statusLabel: String,
    @SerialName("estimated_delivery")
    val estimatedDelivery: DeliveryEstimateResponse?,
    @SerialName("delivered_at")
    val deliveredAt: String?,
    @SerialName("buyer")
    val buyer: PublicUserResponse,
    @SerialName("seller")
    val seller: PublicUserResponse,
    @SerialName("has_review")
    val hasReview: Boolean,
    @SerialName("created_at")
    val createdAt: String?,
    @SerialName("paid_at")
    val paidAt: String?,
    @SerialName("shipped_at")
    val shippedAt: String?,
    @SerialName("completed_at")
    val completedAt: String?,
)
