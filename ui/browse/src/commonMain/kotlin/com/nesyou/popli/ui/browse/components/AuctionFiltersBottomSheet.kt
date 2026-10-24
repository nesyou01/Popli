package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SheetValue.Expanded
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.all_categories
import com.nesyou.popli.resources.apply_filters
import com.nesyou.popli.resources.auction
import com.nesyou.popli.resources.brand
import com.nesyou.popli.resources.buy_now
import com.nesyou.popli.resources.cancel
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.filters
import com.nesyou.popli.resources.good
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.like_new
import com.nesyou.popli.resources.listing_type
import com.nesyou.popli.resources.live
import com.nesyou.popli.resources.location
import com.nesyou.popli.resources.morocco
import com.nesyou.popli.resources.near_me
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.price_amount
import com.nesyou.popli.resources.price_range
import com.nesyou.popli.resources.reset
import com.nesyou.popli.resources.size
import com.nesyou.popli.resources.used
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Immutable
internal data class AuctionFilterSelection(
    val minimumPrice: Float = 0f,
    val maximumPrice: Float = 5000f,
    val brands: Set<String> = emptySet(),
    val sizes: Set<String> = emptySet(),
    val condition: Int = 0,
    val listingType: Int = 0,
    val nearMe: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AuctionFiltersBottomSheet(
    selection: AuctionFilterSelection,
    onDismiss: () -> Unit,
    onApply: (AuctionFilterSelection) -> Unit,
) {
    var draft by remember { mutableStateOf(selection) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = Expanded,
            enabledValues = BOTTOM_SHEET_VALUES
        ),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxWidth().heightIn(max = 760.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.filters),
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(onClick = { draft = AuctionFilterSelection() }) {
                    Text(text = stringResource(Res.string.reset))
                }
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                FilterSection(title = Res.string.price_range) {
                    RangeSlider(
                        value = draft.minimumPrice..draft.maximumPrice,
                        onValueChange = {
                            draft =
                                draft.copy(minimumPrice = it.start, maximumPrice = it.endInclusive)
                        },
                        valueRange = 0f..5000f,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.price_amount,
                                draft.minimumPrice.toInt()
                            )
                        )
                        Text(
                            text = stringResource(
                                Res.string.price_amount,
                                draft.maximumPrice.toInt()
                            )
                        )
                    }
                }
                FilterSection(title = Res.string.brand) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Nike",
                            "Adidas",
                            "New Balance",
                            "Jordan",
                            "Yeezy"
                        ).forEach { brand ->
                            OptionChip(
                                label = brand,
                                selected = brand in draft.brands,
                                onClick = {
                                    draft = draft.copy(brands = draft.brands.toggle(brand))
                                },
                            )
                        }
                    }
                }
                FilterSection(title = Res.string.size) {
                    listOf(
                        (36..41).map(Int::toString),
                        (42..46).map(Int::toString) + "47+"
                    ).forEach { sizes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            sizes.forEach { size ->
                                OptionChip(
                                    label = size,
                                    selected = size in draft.sizes,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        draft = draft.copy(sizes = draft.sizes.toggle(size))
                                    },
                                )
                            }
                        }
                    }
                }
                FilterSection(title = Res.string.condition) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Res.string.all_categories,
                            Res.string.new_label,
                            Res.string.like_new,
                            Res.string.good,
                            Res.string.used
                        )
                            .forEachIndexed { index, label ->
                                OptionChip(
                                    label = stringResource(label),
                                    selected = draft.condition == index,
                                    onClick = { draft = draft.copy(condition = index) },
                                )
                            }
                    }
                }
                FilterSection(title = Res.string.listing_type) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Res.string.all_categories,
                            Res.string.auction,
                            Res.string.buy_now,
                            Res.string.live
                        )
                            .forEachIndexed { index, label ->
                                OptionChip(
                                    label = stringResource(label),
                                    selected = draft.listingType == index,
                                    onClick = { draft = draft.copy(listingType = index) },
                                )
                            }
                    }
                }
                FilterSection(title = Res.string.location) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedCard(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.morocco),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.near_me),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = draft.nearMe,
                                onCheckedChange = { draft = draft.copy(nearMe = it) })
                        }
                    }
                }
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = MaterialTheme.shapes.medium,
                ) { Text(text = stringResource(Res.string.cancel)) }
                Button(
                    onClick = { onApply(draft) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = MaterialTheme.shapes.medium,
                ) { Text(text = stringResource(Res.string.apply_filters)) }
            }
        }
    }
}

private fun Set<String>.toggle(value: String): Set<String> =
    if (value in this) this - value else this + value

@Composable
private fun FilterSection(title: StringResource, content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        TextButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 12.dp),
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(20.dp).rotate(if (expanded) -90f else 90f),
            )
        }
        if (expanded) content()
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) },
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}


@OptIn(ExperimentalMaterial3Api::class)
private val BOTTOM_SHEET_VALUES = setOf(Hidden, Expanded)