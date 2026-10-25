package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.AuctionSort
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.filters
import com.nesyou.popli.resources.ic_arrow_down
import com.nesyou.popli.resources.ic_arrow_up
import com.nesyou.popli.resources.ic_arrow_up_down
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.ic_sliders_horizontal
import com.nesyou.popli.resources.ic_star
import com.nesyou.popli.resources.price_high_to_low
import com.nesyou.popli.resources.price_low_to_high
import com.nesyou.popli.resources.recommended
import com.nesyou.popli.resources.results_count
import com.nesyou.popli.resources.search_in_category
import com.nesyou.popli.resources.sort
import com.nesyou.popli.ui.core.components.AppDropdownMenu
import com.nesyou.popli.ui.core.components.AppDropdownMenuItem
import com.nesyou.popli.ui.core.components.SearchTextField
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionListingsToolbar(
    categoryName: String,
    query: String,
    onQueryChange: (String) -> Unit,
    resultCount: Int,
    activeFilters: Int,
    onOpenFilters: () -> Unit,
    sort: AuctionSort?,
    onSortChange: (AuctionSort?) -> Unit,
) {
    var sortExpanded by remember { mutableStateOf(false) }
    val sortOptions =
        listOf(null, *AuctionSort.entries.toTypedArray())

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = stringResource(Res.string.search_in_category, categoryName),
            )

            BadgedBox(
                badge = {
                    if (activeFilters > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(text = activeFilters.toString())
                        }
                    }
                },
            ) {
                FilledIconButton(
                    onClick = onOpenFilters,
                    modifier = Modifier.size(56.dp),
                    shape = MaterialTheme.shapes.small,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_sliders_horizontal),
                        contentDescription = stringResource(Res.string.filters),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.results_count, resultCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Box {
                OutlinedButton(
                    onClick = { sortExpanded = true },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    ),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        top = 10.dp,
                        bottom = 10.dp,
                        end = 10.dp
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_up_down),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )

                        Text(
                            text = stringResource(sort.label),
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_right),
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(90f),
                        )
                    }
                }

                AppDropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                ) {
                    sortOptions.forEach { option ->
                        AppDropdownMenuItem(
                            text = stringResource(option.dropdownItemLabel),
                            selected = option == sort,
                            leadingIcon = when (option) {
                                null -> Res.drawable.ic_star
                                AuctionSort.PriceAscending -> Res.drawable.ic_arrow_up
                                AuctionSort.PriceDescending -> Res.drawable.ic_arrow_down
                            },
                            onClick = {
                                onSortChange(option)
                                sortExpanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

private val AuctionSort?.label
    get() = when (this) {
        null -> Res.string.sort
        AuctionSort.PriceAscending -> Res.string.price_low_to_high
        AuctionSort.PriceDescending -> Res.string.price_high_to_low
    }

private val AuctionSort?.dropdownItemLabel
    get() = when (this) {
        null -> Res.string.recommended
        AuctionSort.PriceAscending -> Res.string.price_low_to_high
        AuctionSort.PriceDescending -> Res.string.price_high_to_low
    }

