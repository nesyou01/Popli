package com.nesyou.popli.domain.orders.models

import com.nesyou.popli.domain.models.Page

data class OrdersPage(
    val page: Page<Order>,
    val counts: OrderCounts,
)
