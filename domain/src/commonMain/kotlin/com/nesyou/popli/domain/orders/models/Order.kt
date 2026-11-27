package com.nesyou.popli.domain.orders.models

import com.nesyou.popli.domain.user.models.UserSummary

data class Order(
    val id: String,
    val status: String,
    val amountMinor: Long?,
    val currency: String?,
    val quantity: Int,
    val estimatedDelivery: DeliveryEstimate?,
    val deliveredAt: String?,
    val product: OrderProduct,
    val seller: UserSummary,
    val hasReview: Boolean,
)

data class OrderProduct(
    val id: String,
    val title: String,
    val imageUrl: String?,
)
