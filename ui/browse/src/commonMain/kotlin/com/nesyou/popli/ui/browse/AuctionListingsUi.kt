package com.nesyou.popli.ui.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.back
import com.nesyou.popli.resources.empty_collection
import com.nesyou.popli.resources.ic_arrow_back
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.result_count
import com.nesyou.popli.resources.search_in_category
import com.nesyou.popli.ui.browse.components.AuctionFilters
import com.nesyou.popli.ui.common.components.AuctionCard
import com.nesyou.popli.ui.core.components.SearchTextField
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
            AuctionListingsUi(state = state, modifier = modifier)
        }

        else -> null
    }
}

@Composable
fun AuctionListingsUi(state: AuctionListingsState, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf<String?>(null) }
    var ascending by rememberSaveable { mutableStateOf(false) }
    var size by rememberSaveable { mutableStateOf<String?>(null) }
    var condition by rememberSaveable { mutableStateOf<String?>(null) }
    val newCondition = stringResource(Res.string.new_label)
    val auctions = sampleAuctions.filter {
        (it.title.contains(query, ignoreCase = true) || it.seller.contains(
            query,
            ignoreCase = true
        )) &&
                (brand == null || it.title.startsWith(brand!!)) &&
                (size == null || size == (38 + it.id % 7).toString()) &&
                (condition == null || (condition == newCondition) == (it.isNew || it.id % 2 == 0))
    }.let { if (ascending) it.sortedBy { auction -> auction.price } else it }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        state.category,
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { state.eventSink(AuctionListingsEvent.Back) }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(
                key = "search",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                SearchTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(Res.string.search_in_category, state.category)
                )
            }

            item(
                key = "filters",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                AuctionFilters(
                    size = size,
                    onSizeChange = { size = it },
                    condition = condition,
                    onConditionChange = { condition = it },
                    brand = brand,
                    onBrandChange = { brand = it },
                    ascending = ascending,
                    onPriceChange = { ascending = !ascending },
                    onClear = {
                        brand = null; size = null; condition = null; ascending = false; query = ""
                    }
                )
            }

            item(
                key = "count",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Text(
                    text = stringResource(Res.string.result_count, auctions.size),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            items(
                items = auctions,
                key = { it.id }
            ) { auction ->
                AuctionCard(
                    auction = auction.toAuction(
                        imageUrl = Res.getUri("drawable/sneaker_reel.jpg")
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    explore = true
                )
            }

            if (auctions.isEmpty()) {
                item(
                    key = "empty",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    Text(
                        text = stringResource(Res.string.empty_collection),
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                }
            }
        }
    }
}
