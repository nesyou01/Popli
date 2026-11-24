package com.nesyou.popli.ui.profile.bids

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bids_active_count
import com.nesyou.popli.resources.bids_ended_count
import com.nesyou.popli.resources.my_bids
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.ui.common.components.RefreshablePagerLazyColumn
import com.nesyou.popli.ui.core.components.AppTab
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.nesyou.popli.ui.profile.components.ItemFilterTabs
import com.nesyou.popli.ui.profile.components.ListingSummaryCard
import com.nesyou.popli.ui.profile.components.SavedItemSkeleton
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class MyBidsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is MyBidsScreen) ui<MyBidsState> { state, modifier ->
            MyBidsUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun MyBidsUi(state: MyBidsState, modifier: Modifier = Modifier) {
    val items = state.items.collectAsLazyPagingItems()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.my_bids)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(MyBidsEvent.Back) }) },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(top = 10.dp).fillMaxSize()) {
            ItemFilterTabs(modifier = Modifier.padding(horizontal = 16.dp)) {
                AppTab(
                    label = stringResource(Res.string.saved_all_count, state.counts.all),
                    selected = state.filter == BidsFilter.All,
                    onClick = { state.eventSink(MyBidsEvent.Filter(BidsFilter.All)) },
                    modifier = Modifier.weight(1f),
                )
                AppTab(
                    label = stringResource(Res.string.bids_active_count, state.counts.active),
                    selected = state.filter == BidsFilter.Active,
                    onClick = { state.eventSink(MyBidsEvent.Filter(BidsFilter.Active)) },
                    modifier = Modifier.weight(1f),
                )
                AppTab(
                    label = stringResource(Res.string.bids_ended_count, state.counts.ended),
                    selected = state.filter == BidsFilter.Ended,
                    onClick = { state.eventSink(MyBidsEvent.Filter(BidsFilter.Ended)) },
                    modifier = Modifier.weight(1f),
                )
            }
            RefreshablePagerLazyColumn(
                items = items,
                modifier = Modifier.weight(1f),
                skeleton = { SavedItemSkeleton() },
                content = { pagingItems ->
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { it.auctionId },
                        contentType = { "bid" },
                    ) { index ->
                        pagingItems[index]?.let { item ->
                            ListingSummaryCard(
                                item = item,
                                onAction = { state.eventSink(MyBidsEvent.Action(item)) },
                            )
                        }
                    }
                },
            )
        }
    }
}
