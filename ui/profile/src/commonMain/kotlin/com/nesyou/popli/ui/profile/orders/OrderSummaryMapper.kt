package com.nesyou.popli.ui.profile.orders

import com.nesyou.popli.domain.orders.models.Order

internal fun Order.toSummary(): OrderSummary {
    val orderStatus = when (status) {
        "pending" -> OrderStatus.PendingPayment
        "paid" -> OrderStatus.Processing
        "shipped" -> OrderStatus.Shipped
        "completed" -> OrderStatus.Delivered
        "cancelled" -> OrderStatus.Cancelled
        else -> OrderStatus.Unknown
    }
    return OrderSummary(
        id = id,
        title = product.title,
        seller = seller.name?.takeIf { it.isNotBlank() } ?: seller.username.orEmpty(),
        imageUrl = product.imageUrl,
        deliveryDate = when (orderStatus) {
            OrderStatus.Delivered -> deliveredAt?.substringBefore('T')
            OrderStatus.Cancelled -> null
            else -> estimatedDelivery?.let { "${it.from} – ${it.to}" }
        },
        totalMinor = amountMinor,
        currency = currency,
        quantity = quantity,
        status = orderStatus,
    )
}
