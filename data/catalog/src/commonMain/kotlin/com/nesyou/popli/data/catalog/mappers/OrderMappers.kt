package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.responses.DeliveryEstimateResponse
import com.nesyou.popli.data.catalog.responses.OrderResponse
import com.nesyou.popli.data.catalog.responses.OrdersResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.orders.models.DeliveryEstimate
import com.nesyou.popli.domain.orders.models.Order
import com.nesyou.popli.domain.orders.models.OrderCounts
import com.nesyou.popli.domain.orders.models.OrderProduct
import com.nesyou.popli.domain.orders.models.OrdersPage

internal fun OrdersResponse.toDomain(): OrdersPage {
    check(success)
    return OrdersPage(
        page = Page(
            data = ImmutableList(data.map { it.toDomain() }),
            currentPage = meta.page,
            lastPage = ((meta.total + meta.perPage - 1) / meta.perPage)
                .coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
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
    status = status,
    amountMinor = amountMinor,
    currency = currency,
    quantity = quantity,
    estimatedDelivery = estimatedDelivery?.toDomain(),
    deliveredAt = deliveredAt,
    product = OrderProduct(id = product.id, title = product.title, imageUrl = product.imageUrl),
    seller = seller.toDomain(),
    hasReview = hasReview,
)

internal fun DeliveryEstimateResponse.toDomain(): DeliveryEstimate = DeliveryEstimate(
    from = from,
    to = to,
)
