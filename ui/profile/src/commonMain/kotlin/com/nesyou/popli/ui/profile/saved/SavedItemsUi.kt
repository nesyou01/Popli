package com.nesyou.popli.ui.profile.saved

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
import com.nesyou.popli.resources.saved_empty
import com.nesyou.popli.resources.saved_items
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.nesyou.popli.ui.profile.components.SavedItemCard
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
            SavedItemsUi(
                state = state,
                modifier = modifier
            )
        } else null
}

@Composable
private fun SavedItemsUi(
    state: SavedItemsState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            SavedItemsTopBar(
                onBack = { state.eventSink(SavedItemsEvent.Back) }
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(top = 10.dp)
                .fillMaxSize()
        ) {
            val auctionCount = state.items.count { it.isAuction }

            SavedItemsTabs(
                selectedFilter = state.filter,
                auctionCount = auctionCount,
                productCount = state.items.size - auctionCount,
                onFilterSelected = { state.eventSink(SavedItemsEvent.Filter(it)) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            val visible =
                state.items.filter { state.filter == 0 || (state.filter == 1 && it.isAuction) || (state.filter == 2 && !it.isAuction) }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (visible.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(Res.string.saved_empty),
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }

                items(items = visible, key = { it.id }) { item ->
                    SavedItemCard(
                        item = item,
                        onRemove = { state.eventSink(SavedItemsEvent.Remove(item.id)) },
                        onAction = { state.eventSink(SavedItemsEvent.Action(item.id)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedItemsTopBar(
    onBack: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            Text(stringResource(Res.string.saved_items))
        },
        navigationIcon = {
            BackIconButton(
                onClick = onBack
            )
        }
    )
}
