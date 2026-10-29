package com.nesyou.popli.ui.common.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.all_categories
import com.nesyou.popli.resources.ic_grid
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CategoryStrip(
    categories: ImmutableList<Category>,
    selectedCategoryId: Long?,
    onCategorySelected: (Long?) -> Unit,
    rounded: Boolean = false,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            CategoryTab(
                rounded = rounded,
                label = stringResource(Res.string.all_categories),
                isSelected = selectedCategoryId == null,
                onClick = { onCategorySelected(null) },
                icon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_grid),
                        modifier = Modifier.size(22.dp),
                        contentDescription = null
                    )
                }
            )
        }

        items(categories) { category ->
            CategoryTab(
                rounded = rounded,
                label = category.name,
                isSelected = category.id == selectedCategoryId,
                onClick = { onCategorySelected(category.id) },
                icon = {
                    AsyncImage(
                        model = category.iconUrl,
                        modifier = Modifier.size(22.dp),
                        colorFilter = ColorFilter.tint(LocalContentColor.current)
                    )
                }
            )
        }
    }
}


@Composable
private fun CategoryTab(
    modifier: Modifier = Modifier,
    label: String,
    icon: @Composable () -> Unit,
    isSelected: Boolean,
    rounded: Boolean,
    onClick: () -> Unit
) {
    val containerColor =
        animateColorAsState(if (isSelected && !rounded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
    val contentColor =
        animateColorAsState(if (isSelected) { if (rounded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary } else MaterialTheme.colorScheme.onSurface)
    val iconContainerColor =
        animateColorAsState(if (isSelected) { if (rounded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary } else MaterialTheme.colorScheme.surfaceContainerLow)

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .drawBehind {
                drawRect(
                    containerColor.value
                )
            }
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.widthIn(min = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        iconContainerColor.value,
                        if (rounded) CircleShape else MaterialTheme.shapes.small
                    )
                    .padding(if (rounded) 16.dp else 10.dp),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor.value, icon)
            }

            Spacer(Modifier.height(3.dp))

            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp),
                color = contentColor.value
            )
        }
    }
}
