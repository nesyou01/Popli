package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.brand
import com.nesyou.popli.resources.clear_filters
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.filter
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.ic_sliders_horizontal
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.pre_owned
import com.nesyou.popli.resources.price
import com.nesyou.popli.resources.size
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionFilters(
    size: String?,
    onSizeChange: (String?) -> Unit,
    condition: String?,
    onConditionChange: (String?) -> Unit,
    brand: String?,
    onBrandChange: (String?) -> Unit,
    ascending: Boolean,
    onPriceChange: () -> Unit,
    filterChipColors: SelectableChipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        iconColor = MaterialTheme.colorScheme.onSurface
    ),
    onClear: () -> Unit,
) {
    var brandMenu by remember { mutableStateOf(false) }
    var sizeMenu by remember { mutableStateOf(false) }
    var conditionMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = brand != null || ascending || size != null || condition != null,
            onClick = onClear,
            label = {
                Text(
                    text = stringResource(Res.string.filter),
                    style = MaterialTheme.typography.labelMedium
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(Res.drawable.ic_sliders_horizontal),
                    contentDescription = stringResource(Res.string.clear_filters),
                    modifier = Modifier.size(16.dp)
                )
            },
            colors = filterChipColors,
            shape = MaterialTheme.shapes.extraSmall
        )

        FilterMenu(
            label = brand ?: stringResource(Res.string.brand),
            selected = brand != null,
            expanded = brandMenu,
            onClick = { brandMenu = true },
            onDismiss = { brandMenu = false },
            options = listOf("Jordan", "Nike", "Yeezy", "New Balance"),
            colors = filterChipColors,
            onSelect = { onBrandChange(if (brand == it) null else it); brandMenu = false }
        )

        FilterMenu(
            label = size ?: stringResource(Res.string.size),
            selected = size != null,
            expanded = sizeMenu,
            onClick = { sizeMenu = true },
            onDismiss = { sizeMenu = false },
            options = listOf("38", "39", "40", "41", "42", "43", "44"),
            colors = filterChipColors,
            onSelect = { onSizeChange(if (size == it) null else it); sizeMenu = false }
        )

        FilterMenu(
            label = condition ?: stringResource(Res.string.condition),
            selected = condition != null,
            expanded = conditionMenu,
            onClick = { conditionMenu = true },
            onDismiss = { conditionMenu = false },
            options = listOf(
                stringResource(Res.string.new_label),
                stringResource(Res.string.pre_owned)
            ),
            colors = filterChipColors,
            onSelect = {
                onConditionChange(if (condition == it) null else it); conditionMenu = false
            }
        )

        FilterChip(
            selected = ascending,
            onClick = onPriceChange,
            label = {
                Text(
                    text = stringResource(Res.string.price),
                    style = MaterialTheme.typography.labelMedium
                )
            },
            colors = filterChipColors,
            shape = MaterialTheme.shapes.extraSmall
        )
    }
}

@Composable
private fun FilterMenu(
    label: String,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
    colors: SelectableChipColors,
    onDismiss: () -> Unit,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    Box {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium
                )
            },
            trailingIcon = {
                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp).rotate(90f)
                )
            },
            colors = colors,
            shape = MaterialTheme.shapes.extraSmall
        )
        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(text = option) }, onClick = { onSelect(option) })
            }
        }
    }
}
