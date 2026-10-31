package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue.Expanded
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.all_options
import com.nesyou.popli.resources.any_time
import com.nesyou.popli.resources.apply_filters
import com.nesyou.popli.resources.cancel
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.ending_within
import com.nesyou.popli.resources.fair
import com.nesyou.popli.resources.filters
import com.nesyou.popli.resources.good
import com.nesyou.popli.resources.like_new
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.price_amount
import com.nesyou.popli.resources.price_range
import com.nesyou.popli.resources.reset
import com.nesyou.popli.resources.used
import com.nesyou.popli.resources.within_hours
import com.nesyou.popli.resources.within_minutes
import com.nesyou.popli.ui.core.components.AppRangeSlider
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Immutable
data class AuctionFilterSelection(
    val minimumPrice: Float = 0f,
    val maximumPrice: Float = 5000f,
    val condition: ProductCondition? = null,
    val endingInMinutes: Int? = null,
) {
    val activeCount: Int
        get() = (if (minimumPrice > 0f || maximumPrice < 5000f) 1 else 0) +
                (if (condition != null) 1 else 0) +
                (if (endingInMinutes != null) 1 else 0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AuctionFiltersBottomSheet(
    selection: AuctionFilterSelection,
    onDismiss: () -> Unit,
    onApply: (AuctionFilterSelection) -> Unit,
) {
    var draft by remember(selection) { mutableStateOf(selection) }
    val state = rememberRangeSliderState(
        valueRange = 0f..5000f,
        activeRangeStart = draft.minimumPrice,
        activeRangeEnd = draft.maximumPrice
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = Expanded,
            enabledValues = BOTTOM_SHEET_VALUES
        ),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 0.dp,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = 760.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.filters),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = { draft = AuctionFilterSelection() }
                ) {
                    Text(
                        text = stringResource(Res.string.reset),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
            )

            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                FilterSection(
                    title = Res.string.price_range
                ) {
                    AppRangeSlider(

                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.price_amount,
                                draft.minimumPrice.toInt()
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                Res.string.price_amount,
                                draft.maximumPrice.toInt()
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FilterSection(title = Res.string.ending_within) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 18.dp)
                    ) {
                        listOf(null, 15, 30, 60, 180, 1440).forEach { minutes ->
                            OptionChip(
                                label = when {
                                    minutes == null -> stringResource(Res.string.any_time)
                                    minutes < 60 -> stringResource(
                                        Res.string.within_minutes,
                                        minutes
                                    )

                                    else -> stringResource(Res.string.within_hours, minutes / 60)
                                },
                                selected = draft.endingInMinutes == minutes,
                                onClick = { draft = draft.copy(endingInMinutes = minutes) },
                            )
                        }
                    }
                }
                FilterSection(title = Res.string.condition) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 18.dp)
                    ) {
                        listOf(null, *ProductCondition.entries.toTypedArray()).forEach { condition ->
                            OptionChip(
                                label = stringResource(
                                    when (condition) {
                                        null -> Res.string.all_options
                                        ProductCondition.New -> Res.string.new_label
                                        ProductCondition.LikeNew -> Res.string.like_new
                                        ProductCondition.Good -> Res.string.good
                                        ProductCondition.Fair -> Res.string.fair
                                        ProductCondition.Used -> Res.string.used
                                    }
                                ),
                                selected = draft.condition == condition,
                                onClick = { draft = draft.copy(condition = condition) },
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = stringResource(Res.string.cancel),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = { onApply(draft) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = stringResource(Res.string.apply_filters),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSection(title: StringResource, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(bottom = 20.dp)
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        content()
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        selected = selected,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private val BOTTOM_SHEET_VALUES = setOf(Hidden, Expanded)
