package com.nesyou.popli.ui.profile.bids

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
import com.nesyou.popli.resources.bids_active_count
import com.nesyou.popli.resources.bids_ended_count
import com.nesyou.popli.resources.my_bids
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.nesyou.popli.ui.profile.components.ItemFilterTabs
import com.nesyou.popli.ui.profile.components.ListingSummaryCard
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
    val activeCount = state.items.count { it.auction?.status == "active" }
    val visibleItems = state.items.filter {
        when (state.selectedFilter) {
            1 -> it.auction?.status == "active"
            2 -> it.auction?.status != "active"
            else -> true
        }
    }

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
            ItemFilterTabs(
                labels = listOf(
                    stringResource(Res.string.saved_all_count, state.items.size),
                    stringResource(Res.string.bids_active_count, activeCount),
                    stringResource(Res.string.bids_ended_count, state.items.size - activeCount),
                ),
                selectedFilter = state.selectedFilter,
                onFilterSelected = { state.eventSink(MyBidsEvent.Filter(it)) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = visibleItems,
                    key = { it.id }
                ) { item ->
                    ListingSummaryCard(
                        item = item,
                        onRemove = null,
                        onAction = { state.eventSink(MyBidsEvent.Inspect(item)) },
                        isRemoving = false,
                    )
                }
            }
        }
    }
}
