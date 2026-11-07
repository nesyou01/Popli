package com.nesyou.popli.ui.profile.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
) : Presenter<MyOrdersState> {
    @Composable
    override fun present(): MyOrdersState {
        var filter by remember { mutableStateOf(OrdersFilter.All) }
        var selectedOrder by remember { mutableStateOf<OrderSummary?>(null) }
        return MyOrdersState(
            orders = sampleOrders,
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
