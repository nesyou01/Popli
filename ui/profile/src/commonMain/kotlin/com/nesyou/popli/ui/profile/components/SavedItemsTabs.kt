package com.nesyou.popli.ui.profile.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.saved_all_count
import com.nesyou.popli.resources.saved_auctions_count
import com.nesyou.popli.resources.saved_products_count
import org.jetbrains.compose.resources.painterResource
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
    val labels = listOf(
        stringResource(Res.string.saved_all_count, allCount),
        stringResource(Res.string.saved_auctions_count, auctionCount),
        stringResource(Res.string.saved_products_count, productCount),
    )

    ItemFilterTabs(
        labels = labels,
        selectedFilter = selectedFilter,
        onFilterSelected = onFilterSelected,
        modifier = modifier,
        icons = listOf(null, Res.drawable.ic_gavel, Res.drawable.ic_cart),
    )
}

@Composable
internal fun ItemFilterTabs(
    labels: List<String>,
    selectedFilter: Int,
    onFilterSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<org.jetbrains.compose.resources.DrawableResource?> = emptyList(),
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = selectedFilter == index

            val transition = updateTransition(
                targetState = selected,
                label = "savedTabSelection",
            )
            val colors = MaterialTheme.colorScheme
            val backgroundColor by transition.animateColor(label = "savedTabBackground") { isSelected ->
                if (isSelected) colors.primary else colors.surfaceContainer
            }
            val contentColor by transition.animateColor(label = "savedTabContent") { isSelected ->
                if (isSelected) colors.onPrimary else colors.onSurfaceVariant
            }

            Surface(
                onClick = { onFilterSelected(index) },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small,
                color = backgroundColor,
                contentColor = contentColor,
            ) {
                Row(
                    modifier = Modifier.height(40.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    icons.getOrNull(index)?.let { icon ->
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }

                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
