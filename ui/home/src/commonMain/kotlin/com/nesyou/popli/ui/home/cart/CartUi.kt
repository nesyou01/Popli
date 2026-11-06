package com.nesyou.popli.ui.home.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.cart
import com.nesyou.popli.resources.cart_empty
import com.nesyou.popli.resources.cart_empty_description
import com.nesyou.popli.resources.empty_cart_illustration
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.common.components.RefreshablePagerLazyColumn
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.home.components.CartItemCard
import com.nesyou.popli.ui.home.components.CartItemSkeleton
import com.nesyou.popli.ui.home.components.CartSummary
import com.nesyou.popli.ui.navigation.CartScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class CartUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is CartScreen -> ui<CartState> { state, modifier ->
            CartUi(state = state, modifier = modifier)
        }

        else -> null
    }
}

@Composable
fun CartUi(
    state: CartState,
    modifier: Modifier = Modifier,
) {

    val items = state.items.collectAsLazyPagingItems()


    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CartTopBar(
                onBack = { state.eventSink(CartEvent.Back) }
            )
        },
        bottomBar = {
            val loadedItems = items.itemSnapshotList.items

            CartSummary(
                totals = loadedItems.groupBy { it.currency }.toList().sortedBy { it.first }
                    .associate { (currency, lines) -> currency to lines.sumOf { it.lineTotalMinor } },
                itemCount = loadedItems.sumOf { it.quantity },
                enabled = items.loadState.refresh is LoadState.NotLoading &&
                        state.updating.isEmpty() && items.loadState.append.endOfPaginationReached,
                onCheckout = { },
            )
        },
    ) { padding ->
        RefreshablePagerLazyColumn(
            items = items,
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            skeleton = { CartItemSkeleton() },
            empty = {
                EmptyState(
                    illustration = Res.drawable.empty_cart_illustration,
                    title = stringResource(Res.string.cart_empty),
                    description = stringResource(Res.string.cart_empty_description),
                    modifier = Modifier.fillParentMaxSize(),
                )
            },
        ) { pagingItems ->
            items(
                count = pagingItems.itemCount,
                key = pagingItems.itemKey { it.variantId },
                contentType = { "product" },
            ) { index ->
                pagingItems[index]?.let { item ->
                    CartItemCard(
                        item = item,
                        enabled = item.variantId !in state.updating,
                        onEvent = state.eventSink,
                    )
                }
            }
        }
    }
}


@Composable
private fun CartTopBar(
    onBack: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            Text(stringResource(Res.string.cart))
        },
        navigationIcon = {
            BackIconButton(onClick = onBack)
        },
    )
}
