package com.nesyou.popli.ui.profile.shop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.close
import com.nesyou.popli.resources.empty_collection
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_settings
import com.nesyou.popli.resources.ic_share
import com.nesyou.popli.resources.list_an_item
import com.nesyou.popli.resources.my_shop
import com.nesyou.popli.resources.no_items_filter_description
import com.nesyou.popli.resources.no_reviews_yet
import com.nesyou.popli.resources.price_in_mad
import com.nesyou.popli.resources.settings
import com.nesyou.popli.resources.share
import com.nesyou.popli.resources.share_unavailable
import com.nesyou.popli.resources.shop_reviews_description
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.common.components.IconLabel
import com.nesyou.popli.ui.common.components.ProfileHeader
import com.nesyou.popli.ui.common.components.ProfileStats
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyShopScreen
import com.nesyou.popli.ui.profile.shop.components.ShopFilters
import com.nesyou.popli.ui.profile.shop.components.ShopProductCard
import com.nesyou.popli.ui.profile.shop.components.ShopTabs
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Inject
class ShopUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is MyShopScreen) ui<ShopState> { state, modifier ->
            ShopUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun ShopUi(state: ShopState, modifier: Modifier = Modifier) {
    var selectedProduct by remember { mutableStateOf<ShopProduct?>(null) }
    var showShareMessage by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(Res.string.my_shop))
                },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(ShopEvent.Back) }) },
                actions = {
                    IconButton(onClick = { showShareMessage = true }) {
                        IconLabel(
                            icon = Res.drawable.ic_share,
                            label = Res.string.share,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(onClick = { state.eventSink(ShopEvent.EditShop) }) {
                        IconLabel(
                            icon = Res.drawable.ic_settings,
                            label = Res.string.settings,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface {
                Button(
                    onClick = { state.eventSink(ShopEvent.ListItem) },
                    modifier = Modifier.navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth().height(54.dp),
                    shape = MaterialTheme.shapes.large,
                ) {
                    IconLabel(
                        icon = Res.drawable.ic_add,
                        label = Res.string.list_an_item,
                        size = 24.dp
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = stringResource(Res.string.list_an_item),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            state.profile?.let { profile ->
                item(key = "profile", span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        ProfileHeader(
                            profile = profile,
                            onChangePhoto = { state.eventSink(ShopEvent.EditShop) },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        ProfileStats(profile = profile)
                    }
                }
            }

            item(key = "tabs", span = { GridItemSpan(maxLineSpan) }) {
                ShopTabs(
                    tab = state.tab,
                    onTabSelected = { state.eventSink(ShopEvent.TabSelected(it)) })
            }

            if (state.tab != ShopTab.Reviews) {
                item(key = "filters", span = { GridItemSpan(maxLineSpan) }) {
                    ShopFilters(
                        filter = state.filter,
                        counts = state.counts,
                        onFilterSelected = { state.eventSink(ShopEvent.FilterSelected(it)) },
                    )
                }
            }
            if (state.products.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        title = stringResource(if (state.tab == ShopTab.Reviews) Res.string.no_reviews_yet else Res.string.empty_collection),
                        description = stringResource(if (state.tab == ShopTab.Reviews) Res.string.shop_reviews_description else Res.string.no_items_filter_description),
                    )
                }
            }
            items(
                items = state.products,
                key = { it.id },
                contentType = { "shopProduct" }) { product ->
                ShopProductCard(product = product, onClick = { selectedProduct = product })
            }
        }
    }

    selectedProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { selectedProduct = null },
            title = { Text(stringResource(product.title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Image(
                        painter = painterResource(product.image),
                        contentDescription = stringResource(product.title),
                        modifier = Modifier.fillMaxWidth().aspectRatio(1.5f),
                        contentScale = ContentScale.Crop,
                    )
                    Text(
                        text = stringResource(Res.string.price_in_mad, product.priceMinor / 100),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    selectedProduct = null
                }) { Text(stringResource(Res.string.close)) }
            },
        )
    }
    if (showShareMessage) {
        AlertDialog(
            onDismissRequest = { showShareMessage = false },
            text = { Text(stringResource(Res.string.share_unavailable)) },
            confirmButton = {
                TextButton(onClick = {
                    showShareMessage = false
                }) { Text(stringResource(Res.string.close)) }
            },
        )
    }
}
