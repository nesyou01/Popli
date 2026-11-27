package com.nesyou.popli.ui.profile.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.active_count
import com.nesyou.popli.resources.close
import com.nesyou.popli.resources.completed_count
import com.nesyou.popli.resources.my_orders
import com.nesyou.popli.resources.order_number
import com.nesyou.popli.resources.order_total
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.resources.sold_by
import com.nesyou.popli.ui.common.components.RefreshablePagerLazyColumn
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.core.components.AppTab
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyOrdersScreen
import com.nesyou.popli.ui.profile.components.ItemFilterTabs
import com.nesyou.popli.ui.profile.components.OrderCard
import com.nesyou.popli.ui.profile.components.OrderCardSkeleton
import com.nesyou.popli.ui.profile.components.OrderStatusBadge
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
    val items = state.orders.collectAsLazyPagingItems()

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
            ItemFilterTabs(modifier = Modifier.padding(horizontal = 16.dp)) {
                AppTab(
                    label = stringResource(Res.string.saved_all_count, state.counts.all),
                    selected = state.filter == OrdersFilter.All,
                    onClick = { state.eventSink(MyOrdersEvent.Filter(OrdersFilter.All)) },
                    modifier = Modifier.weight(1f),
                )
                AppTab(
                    label = stringResource(Res.string.active_count, state.counts.active),
                    selected = state.filter == OrdersFilter.Active,
                    onClick = { state.eventSink(MyOrdersEvent.Filter(OrdersFilter.Active)) },
                    modifier = Modifier.weight(1f),
                )
                AppTab(
                    label = stringResource(Res.string.completed_count, state.counts.completed),
                    selected = state.filter == OrdersFilter.Completed,
                    onClick = { state.eventSink(MyOrdersEvent.Filter(OrdersFilter.Completed)) },
                    modifier = Modifier.weight(1f),
                )
            }

            RefreshablePagerLazyColumn(
                items = items,
                modifier = Modifier.weight(1f),
                skeleton = { OrderCardSkeleton() },
                content = { pagingItems ->
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { it.id },
                        contentType = { "order" },
                    ) { index ->
                        pagingItems[index]?.let { order ->
                            OrderCard(
                                order = order.toSummary(),
                                onDetails = { state.eventSink(MyOrdersEvent.Details(order)) },
                            )
                        }
                    }
                },
            )
        }
    }
    state.selectedOrder?.let { order ->
        val summary = order.toSummary()
        AlertDialog(
            onDismissRequest = { state.eventSink(MyOrdersEvent.Details(null)) },
            title = { Text(stringResource(Res.string.order_number, summary.id)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OrderStatusBadge(status = summary.status, label = summary.status.label())
                    Text(summary.title)
                    if (summary.seller.isNotBlank()) {
                        Text(stringResource(Res.string.sold_by, summary.seller))
                    }
                    if (summary.totalMinor != null && summary.currency != null) {
                        Text(stringResource(Res.string.order_total))
                        Text(formatBid(minor = summary.totalMinor, currency = summary.currency))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { state.eventSink(MyOrdersEvent.Details(null)) }) {
                    Text(stringResource(Res.string.close))
                }
            },
        )
    }
}
