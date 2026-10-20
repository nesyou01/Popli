package com.nesyou.popli.ui.home.components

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.all_categories
import com.nesyou.popli.resources.beauty
import com.nesyou.popli.resources.collectibles
import com.nesyou.popli.resources.electronics
import com.nesyou.popli.resources.fashion
import com.nesyou.popli.resources.ic_bottle
import com.nesyou.popli.resources.ic_card
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_grid
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_radio
import com.nesyou.popli.resources.ic_shirt
import com.nesyou.popli.resources.ic_shoe
import com.nesyou.popli.resources.live
import com.nesyou.popli.resources.sneakers
import com.nesyou.popli.resources.vintage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CategoryStrip() {
    var selected by remember { mutableIntStateOf(0) }
    val labels = listOf(
        Res.string.all_categories,
        Res.string.live,
        Res.string.sneakers,
        Res.string.fashion,
        Res.string.collectibles,
        Res.string.electronics,
        Res.string.beauty,
        Res.string.vintage
    )
    val icons = listOf(
        Res.drawable.ic_grid,
        Res.drawable.ic_radio,
        Res.drawable.ic_shoe,
        Res.drawable.ic_shirt,
        Res.drawable.ic_card,
        Res.drawable.ic_phone,
        Res.drawable.ic_bottle,
        Res.drawable.ic_clock
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(labels.size) { index ->
            val isSelected = selected == index
            val containerColor =
                animateColorAsState(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            val contentColor =
                animateColorAsState(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
            val iconContainerColor =
                animateColorAsState(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow)

            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .drawBehind {
                        drawRect(
                            containerColor.value
                        )
                    }
                    .clickable { selected = index }
            ) {
                Column(
                    modifier = Modifier.widthIn(min = 52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                iconContainerColor.value,
                                MaterialTheme.shapes.small
                            )
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(icons[index]),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = contentColor.value
                        )
                    }

                    Spacer(Modifier.height(3.dp))

                    Text(
                        stringResource(labels[index]),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp),
                        color = contentColor.value
                    )
                }
            }
        }
    }
}
