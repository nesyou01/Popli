package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auctions
import com.nesyou.popli.resources.items
import com.nesyou.popli.resources.reviews
import com.nesyou.popli.resources.sold
import com.nesyou.popli.ui.core.components.AppTab
import com.nesyou.popli.ui.profile.shop.ShopTab
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ShopTabs(tab: ShopTab, onTabSelected: (ShopTab) -> Unit, modifier: Modifier = Modifier) {
    ItemFilterTabs(modifier = modifier) {
        ShopTab.entries.forEach { entry ->
            val label = when (entry) {
                ShopTab.Items -> Res.string.items
                ShopTab.Auctions -> Res.string.auctions
                ShopTab.Reviews -> Res.string.reviews
                ShopTab.Sold -> Res.string.sold
            }

            AppTab(
                label = stringResource(label),
                selected = tab == entry,
                onClick = { onTabSelected(entry) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
