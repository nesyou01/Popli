package com.nesyou.popli.ui.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.itemKey
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.back
import com.nesyou.popli.resources.empty_collection
import com.nesyou.popli.resources.ic_arrow_back
import com.nesyou.popli.ui.browse.components.AuctionFilterSelection
import com.nesyou.popli.ui.browse.components.AuctionFiltersBottomSheet
import com.nesyou.popli.ui.browse.components.AuctionListingsLoadState
import com.nesyou.popli.ui.browse.components.AuctionListingsToolbar
import com.nesyou.popli.ui.browse.components.auctionListingsLoadingSkeleton
import com.nesyou.popli.ui.common.components.AuctionCard
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Inject
class AuctionListingsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is AuctionListingsScreen -> ui<AuctionListingsState> { state, modifier ->
            AuctionListingsUi(
                state = state,
                modifier = modifier,
                categoryName = screen.category
            )
        }

        else -> null
    }
}

@Composable
fun AuctionListingsUi(
    state: AuctionListingsState,
    modifier: Modifier = Modifier,
    categoryName: String?
) {
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(0) }
    var filters by remember { mutableStateOf(AuctionFilterSelection()) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    if (showFilters) {
        AuctionFiltersBottomSheet(
            selection = filters,
            onDismiss = { showFilters = false },
            onApply = {
                filters = it
                showFilters = false
            },
        )
    }
    val auctions = state.auctions
    val refresh = auctions.loadState.refresh
    val append = auctions.loadState.append

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = categoryName ?: "",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { state.eventSink(AuctionListingsEvent.Back) }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(
                key = "toolbar",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                AuctionListingsToolbar(
                    categoryName = categoryName.orEmpty(),
                    query = query,
                    onQueryChange = { query = it },
                    resultCount = auctions.itemCount,
                    selection = filters,
                    onSelectionChange = { filters = it },
                    onOpenFilters = { showFilters = true },
                    sort = sort,
                    onSortChange = { sort = it },
                )
            }

            items(
                count = auctions.itemCount,
                key = auctions.itemKey { it.id },
                contentType = { "auction" },
            ) { index ->
                auctions[index]?.let { auction ->
                    AuctionCard(
                        auction = auction,
                        modifier = Modifier.fillMaxWidth(),
                        explore = true,
                    )
                }
            }

            if (refresh is LoadState.Loading && auctions.itemCount == 0) {
                auctionListingsLoadingSkeleton()
            } else if (refresh is LoadState.Error) {
                item(
                    key = "refresh",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    AuctionListingsLoadState(
                        loadState = refresh,
                        onRetry = auctions::retry,
                    )
                }
            } else if (refresh is LoadState.NotLoading && auctions.itemCount == 0) {
                item(
                    key = "empty",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Text(
                        text = stringResource(Res.string.empty_collection),
                        modifier = Modifier.padding(vertical = 32.dp),
                    )
                }
            }

            if (refresh is LoadState.NotLoading &&
                (append is LoadState.Loading || append is LoadState.Error)
            ) {
                item(
                    key = "append",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    AuctionListingsLoadState(
                        loadState = append,
                        onRetry = auctions::retry,
                    )
                }
            }
        }
    }
}
