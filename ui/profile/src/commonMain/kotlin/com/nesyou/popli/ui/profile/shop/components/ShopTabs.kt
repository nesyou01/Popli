package com.nesyou.popli.ui.profile.shop.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.active_count
import com.nesyou.popli.resources.auctions
import com.nesyou.popli.resources.drafts_count
import com.nesyou.popli.resources.items
import com.nesyou.popli.resources.reviews
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.resources.sold_count
import com.nesyou.popli.ui.profile.shop.ShopFilter
import com.nesyou.popli.ui.profile.shop.ShopTab
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ShopTabs(tab: ShopTab, onTabSelected: (ShopTab) -> Unit, modifier: Modifier = Modifier) {
    SecondaryTabRow(
        selectedTabIndex = tab.ordinal,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        ShopTab.entries.forEach { entry ->
            val label = when (entry) {
                ShopTab.Items -> Res.string.items
                ShopTab.Auctions -> Res.string.auctions
                ShopTab.Reviews -> Res.string.reviews
            }
            Tab(
                selected = tab == entry,
                onClick = { onTabSelected(entry) },
                text = { Text(stringResource(label)) },
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ShopFilters(
    filter: ShopFilter,
    counts: ImmutableList<Int>,
    onFilterSelected: (ShopFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(count = ShopFilter.entries.size, key = { it }) { index ->
            val entry = ShopFilter.entries[index]
            val label = when (entry) {
                ShopFilter.All -> Res.string.saved_all_count
                ShopFilter.Active -> Res.string.active_count
                ShopFilter.Sold -> Res.string.sold_count
                ShopFilter.Drafts -> Res.string.drafts_count
            }
            FilterChip(
                selected = entry == filter,
                onClick = { onFilterSelected(entry) },
                label = { Text(text = stringResource(label, counts[index]), style = MaterialTheme.typography.labelMedium) },
                shape = MaterialTheme.shapes.extraLarge,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}
