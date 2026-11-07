package com.nesyou.popli.ui.profile.orders

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Immutable
data class OrderSummary(
    val id: String,
    val title: String,
    val variant: String,
    val seller: String,
    val imageUrl: String,
    val placedDate: String,
    val deliveryDate: String,
    val totalMinor: Long,
    val currency: String,
    val quantity: Int,
    val status: OrderStatus,
)

enum class OrderStatus { Processing, Shipped, Delivered }
enum class OrdersFilter { All, Active, Completed }

@Stable
data class MyOrdersState(
    val orders: List<OrderSummary>,
    val filter: OrdersFilter,
    val selectedOrder: OrderSummary?,
    val eventSink: (MyOrdersEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MyOrdersEvent : CircuitUiEvent {
    data object Back : MyOrdersEvent
    data class Filter(val value: OrdersFilter) : MyOrdersEvent
    data class Details(val order: OrderSummary?) : MyOrdersEvent
}
