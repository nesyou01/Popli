package com.nesyou.popli.domain.orders.models

import com.nesyou.popli.domain.user.models.PublicUser

data class Order(
    val id: Long,
    val orderNumber: String,
    val auctionId: Long,
    val title: String,
    val imageUrl: String?,
    val attributes: Map<String, String>,
    val quantity: Int,
    val amountMinor: Long,
    val currency: String,
    val status: String,
    val statusLabel: String,
    val estimatedDelivery: DeliveryEstimate?,
    val deliveredAt: String?,
    val buyer: PublicUser,
    val seller: PublicUser,
    val hasReview: Boolean,
    val createdAt: String?,
    val paidAt: String?,
    val shippedAt: String?,
    val completedAt: String?,
)
