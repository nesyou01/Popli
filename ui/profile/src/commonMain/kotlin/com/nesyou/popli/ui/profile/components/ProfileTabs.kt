package com.nesyou.popli.ui.profile.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bids
import com.nesyou.popli.resources.favorites
import com.nesyou.popli.resources.listings
import com.nesyou.popli.resources.reviews
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileTabs(selectedTab: Int, onSelect: (Int) -> Unit) {
    PrimaryTabRow(
        selectedTabIndex = selectedTab
    ) {
        listOf(
            Res.string.listings,
            Res.string.favorites,
            Res.string.bids,
            Res.string.reviews
        ).forEachIndexed { index, label ->
            Tab(
                selected = selectedTab == index,
                onClick = { onSelect(index) },
                text = {
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
