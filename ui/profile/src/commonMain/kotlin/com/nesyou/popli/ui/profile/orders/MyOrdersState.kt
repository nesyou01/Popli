package com.nesyou.popli.ui.profile.orders

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.PagingData
import com.nesyou.popli.domain.orders.models.Order
import com.nesyou.popli.domain.orders.models.OrderCounts
import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.coroutines.flow.Flow

@Immutable
data class OrderSummary(
    val id: String,
    val title: String,
    val variant: String,
    val seller: String,
    val imageUrl: String?,
    val placedDate: String?,
    val deliveryDate: String?,
    val totalMinor: Long,
    val currency: String,
    val quantity: Int,
    val status: OrderStatus,
    val statusLabel: String,
)

enum class OrderStatus { PendingPayment, Processing, Shipped, Delivered, Cancelled, Unknown }

@Stable
data class MyOrdersState(
    val orders: Flow<PagingData<Order>>,
    val counts: OrderCounts,
    val filter: OrdersFilter,
    val selectedOrder: Order?,
    val eventSink: (MyOrdersEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MyOrdersEvent : CircuitUiEvent {
    data object Back : MyOrdersEvent
    data class Filter(val value: OrdersFilter) : MyOrdersEvent
    data class Details(val order: Order?) : MyOrdersEvent
}
