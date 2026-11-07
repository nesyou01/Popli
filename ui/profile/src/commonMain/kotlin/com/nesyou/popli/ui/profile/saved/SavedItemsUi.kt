package com.nesyou.popli.ui.profile.saved

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.saved_items
import com.nesyou.popli.ui.common.components.RefreshablePagerLazyColumn
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.nesyou.popli.ui.profile.components.ListingSummaryCard
import com.nesyou.popli.ui.profile.components.SavedItemSkeleton
import com.nesyou.popli.ui.profile.components.SavedItemsTabs
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class SavedItemsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is SavedItemsScreen) ui<SavedItemsState> { state, modifier ->
            SavedItemsUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun SavedItemsUi(
    state: SavedItemsState,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = LocalSnackbarHostState.current
    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
            state.eventSink(SavedItemsEvent.DismissError)
        }
    }
    val items = state.items.collectAsLazyPagingItems()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.saved_items)) },
                navigationIcon = {
                    BackIconButton(onClick = { state.eventSink(SavedItemsEvent.Back) })
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(top = 10.dp).fillMaxSize(),
        ) {
            SavedItemsTabs(
                selectedFilter = state.filter.ordinal,
                allCount = state.counts.all,
                auctionCount = state.counts.auctions,
                productCount = state.counts.products,
                onFilterSelected = { state.eventSink(SavedItemsEvent.Filter(FavoritesFilter.entries[it])) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )


            RefreshablePagerLazyColumn(
                items = items,
                modifier = Modifier.weight(1f),
                skeleton = {
                    SavedItemSkeleton()
                },
                content = { items ->
                    items(
                        count = items.itemCount,
                        key = items.itemKey { it.savedKey },
                        contentType = { "favorite" },
                    ) { index ->
                        items[index]?.let { item ->
                            ListingSummaryCard(
                                item = item,
                                isRemoving = item.savedKey in state.removing,
                                onRemove = { state.eventSink(SavedItemsEvent.Remove(item)) },
                                onAction = { state.eventSink(SavedItemsEvent.Action(item)) },
                            )
                        }
                    }
                }
            )
        }
    }
}
