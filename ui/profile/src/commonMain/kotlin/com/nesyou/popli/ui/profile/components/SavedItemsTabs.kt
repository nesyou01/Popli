package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.resources.saved_auctions_count
import com.nesyou.popli.resources.saved_products_count
import com.nesyou.popli.ui.core.components.AppTab
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedItemsTabs(
    selectedFilter: Int,
    allCount: Long,
    auctionCount: Long,
    productCount: Long,
    onFilterSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItemFilterTabs(modifier = modifier) {
        AppTab(
            label = stringResource(Res.string.saved_all_count, allCount),
            selected = selectedFilter == 0,
            onClick = { onFilterSelected(0) },
            modifier = Modifier.weight(1f),
        )
        AppTab(
            label = stringResource(Res.string.saved_auctions_count, auctionCount),
            selected = selectedFilter == 1,
            onClick = { onFilterSelected(1) },
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_gavel,
        )
        AppTab(
            label = stringResource(Res.string.saved_products_count, productCount),
            selected = selectedFilter == 2,
            onClick = { onFilterSelected(2) },
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_cart,
        )
    }
}
