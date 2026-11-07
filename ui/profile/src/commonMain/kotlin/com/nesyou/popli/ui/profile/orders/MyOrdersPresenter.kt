package com.nesyou.popli.ui.profile.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.catalog.paging.MyOrdersPager
import com.nesyou.popli.domain.orders.models.Order
import com.nesyou.popli.domain.orders.models.OrderCounts
import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.nesyou.popli.ui.navigation.MyOrdersScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class MyOrdersPresenter(
    @Assisted private val navigator: Navigator,
    private val myOrdersPager: MyOrdersPager,
) : Presenter<MyOrdersState> {
    @Composable
    override fun present(): MyOrdersState {
        var filter by remember { mutableStateOf(OrdersFilter.All) }
        var selectedOrder by remember { mutableStateOf<Order?>(null) }
        var counts by remember { mutableStateOf(OrderCounts(all = 0, active = 0, completed = 0)) }
        val orders = key(filter) {
            val pagingScope = rememberCoroutineScope()
            remember {
                myOrdersPager(
                    filter = filter,
                    onCountsChanged = { counts = it },
                ).flow.cachedIn(pagingScope)
            }
        }
        return MyOrdersState(
            orders = orders,
            counts = counts,
            filter = filter,
            selectedOrder = selectedOrder,
        ) { event ->
            when (event) {
                MyOrdersEvent.Back -> navigator.pop()
                is MyOrdersEvent.Filter -> filter = event.value
                is MyOrdersEvent.Details -> selectedOrder = event.order
            }
        }
    }
}

@Inject
class MyOrdersPresenterFactory(
    private val presenter: (Navigator) -> MyOrdersPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is MyOrdersScreen) presenter(navigator) else null
}
