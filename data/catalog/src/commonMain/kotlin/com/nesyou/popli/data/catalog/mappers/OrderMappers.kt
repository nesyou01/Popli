package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.responses.DeliveryEstimateResponse
import com.nesyou.popli.data.catalog.responses.OrderResponse
import com.nesyou.popli.data.catalog.responses.OrdersResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.orders.models.DeliveryEstimate
import com.nesyou.popli.domain.orders.models.Order
import com.nesyou.popli.domain.orders.models.OrderCounts
import com.nesyou.popli.domain.orders.models.OrdersPage

internal fun OrdersResponse.toDomain(): OrdersPage {
    return OrdersPage(
        page = Page(
            data = ImmutableList(data.map { it.toDomain() }),
            currentPage = meta.currentPage,
            lastPage = meta.lastPage,
            perPage = meta.perPage,
            total = meta.total,
        ),
        counts = OrderCounts(
            all = meta.counts.all,
            active = meta.counts.active,
            completed = meta.counts.completed,
        ),
    )
}

internal fun OrderResponse.toDomain(): Order = Order(
    id = id,
    orderNumber = orderNumber,
    auctionId = auctionId,
    title = title,
    imageUrl = imageUrl,
    attributes = attributes.toMap(),
    quantity = quantity,
    amountMinor = amountMinor,
    currency = currency,
    status = status,
    statusLabel = statusLabel,
    estimatedDelivery = estimatedDelivery?.toDomain(),
    deliveredAt = deliveredAt,
    buyer = buyer.toDomain(),
    seller = seller.toDomain(),
    hasReview = hasReview,
    createdAt = createdAt,
    paidAt = paidAt,
    shippedAt = shippedAt,
    completedAt = completedAt,
)

internal fun DeliveryEstimateResponse.toDomain(): DeliveryEstimate = DeliveryEstimate(
    from = from,
    to = to,
)
