package com.nesyou.popli.ui.profile.orders

import com.nesyou.popli.domain.orders.models.Order

internal fun Order.toSummary(): OrderSummary {
    val orderStatus = when (statusLabel) {
        "Pending payment" -> OrderStatus.PendingPayment
        "Processing" -> OrderStatus.Processing
        "Shipped" -> OrderStatus.Shipped
        "Delivered" -> OrderStatus.Delivered
        "Cancelled" -> OrderStatus.Cancelled
        else -> OrderStatus.Unknown
    }
    return OrderSummary(
        id = orderNumber,
        title = title,
        variant = attributes.values.filter { it.isNotBlank() }.joinToString(" · "),
        seller = seller.name.ifBlank { seller.username.orEmpty() },
        imageUrl = imageUrl,
        placedDate = createdAt?.substringBefore('T'),
        deliveryDate = if (orderStatus == OrderStatus.Delivered) {
            deliveredAt?.substringBefore('T')
        } else if (orderStatus == OrderStatus.Cancelled) {
            null
        } else {
            estimatedDelivery?.let { "${it.from} – ${it.to}" }
        },
        totalMinor = amountMinor,
        currency = currency,
        quantity = quantity,
        status = orderStatus,
        statusLabel = statusLabel,
    )
}
