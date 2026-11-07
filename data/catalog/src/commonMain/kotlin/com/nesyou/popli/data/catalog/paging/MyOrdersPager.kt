package com.nesyou.popli.data.catalog.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.orders.models.Order
import com.nesyou.popli.domain.orders.models.OrderCounts
import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.nesyou.popli.domain.orders.repositories.OrdersRepository
import me.tatarka.inject.annotations.Inject

@Inject
class MyOrdersPager(
    private val repository: OrdersRepository,
) {
    operator fun invoke(
        filter: OrdersFilter = OrdersFilter.All,
        onCountsChanged: (OrderCounts) -> Unit = {},
    ): Pager<Int, Order> =
        pagePager { page, perPage ->
            repository.getOrders(
                page = page,
                perPage = perPage,
                filter = filter,
            ).also { onCountsChanged(it.counts) }.page
        }
}
