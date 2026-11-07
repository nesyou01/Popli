package com.nesyou.popli.ui.profile.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.active_count
import com.nesyou.popli.resources.completed_count
import com.nesyou.popli.resources.my_orders
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyOrdersScreen
import com.nesyou.popli.ui.profile.components.ItemFilterTabs
import com.nesyou.popli.ui.profile.components.OrderCard
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class MyOrdersUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is MyOrdersScreen) ui<MyOrdersState> { state, modifier ->
            MyOrdersUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun MyOrdersUi(state: MyOrdersState, modifier: Modifier = Modifier) {
    val activeCount = state.orders.count { it.status != OrderStatus.Delivered }
    val visibleOrders = state.orders.filter {
        when (state.filter) {
            OrdersFilter.All -> true
            OrdersFilter.Active -> it.status != OrderStatus.Delivered
            OrdersFilter.Completed -> it.status == OrderStatus.Delivered
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.my_orders)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(MyOrdersEvent.Back) }) },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(top = 10.dp).fillMaxSize()) {
            ItemFilterTabs(
                labels = listOf(
                    stringResource(Res.string.saved_all_count, state.orders.size),
                    stringResource(Res.string.active_count, activeCount),
                    stringResource(Res.string.completed_count, state.orders.size - activeCount),
                ),
                selectedFilter = state.filter.ordinal,
                onFilterSelected = { state.eventSink(MyOrdersEvent.Filter(OrdersFilter.entries[it])) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(items = visibleOrders, key = { it.id }, contentType = { "order" }) { order ->
                    OrderCard(
                        order = order,
                        onDetails = { state.eventSink(MyOrdersEvent.Details(order)) },
                    )
                }
            }
        }
    }
}
