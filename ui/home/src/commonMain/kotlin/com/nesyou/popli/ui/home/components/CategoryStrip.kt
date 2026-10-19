package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(labels.size) { index ->
            Surface(
                onClick = { selected = index },
                shape = MaterialTheme.shapes.large,
                color = if (selected == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    Modifier.widthIn(min = 52.dp).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painterResource(icons[index]),
                        null,
                        Modifier.size(24.dp),
                        tint = if (selected == index) MaterialTheme.colorScheme.onPrimary else if (index == 1) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(stringResource(labels[index]), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
