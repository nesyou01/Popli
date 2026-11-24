package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.responses.OrdersResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.getBody
import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.nesyou.popli.domain.orders.models.OrdersPage
import com.nesyou.popli.domain.orders.repositories.OrdersRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class OrdersRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
) : OrdersRepository {

    override suspend fun getOrders(page: Int, perPage: Int, filter: OrdersFilter): OrdersPage =
        withContext(appDispatchers.io) {
            require(page >= 1)
            require(perPage in 1..100)
            httpClient.getBody<OrdersResponse>("orders/mine") {
                parameter(key = "page", value = page)
                parameter(key = "perPage", value = perPage)
                parameter(key = "status", value = filter.value)
            }.toDomain()
        }

}
