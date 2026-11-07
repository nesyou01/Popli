package com.nesyou.popli.domain.orders.repositories

import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.nesyou.popli.domain.orders.models.OrdersPage

interface OrdersRepository {
    suspend fun getOrders(
        page: Int = 1,
        perPage: Int = 20,
        filter: OrdersFilter = OrdersFilter.All,
    ): OrdersPage
}
