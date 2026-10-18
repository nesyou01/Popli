package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_add_filled
import com.nesyou.popli.resources.ic_home
import com.nesyou.popli.resources.ic_home_filled
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.resources.ic_notification_filled
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.ic_profile_filled
import com.nesyou.popli.resources.ic_search
import com.nesyou.popli.resources.ic_search_filled
import com.nesyou.popli.resources.main_activity
import com.nesyou.popli.resources.main_explore
import com.nesyou.popli.resources.main_home
import com.nesyou.popli.resources.main_profile
import com.nesyou.popli.resources.main_sell
import com.nesyou.popli.ui.home.main.MainDestination
import com.nesyou.popli.ui.home.main.MainEvent
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainBottomBar(selected: MainDestination, eventSink: (MainEvent) -> Unit) {
    Surface(
        shadowElevation = 4.dp
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainDestination.entries.forEach { destination ->
                val active = selected == destination
                val (icon, label) = when (destination) {
                    MainDestination.Home -> (if (active) Res.drawable.ic_home_filled else Res.drawable.ic_home) to Res.string.main_home
                    MainDestination.Explore -> (if (active) Res.drawable.ic_search_filled else Res.drawable.ic_search) to Res.string.main_explore
                    MainDestination.Sell -> (if (active) Res.drawable.ic_add_filled else Res.drawable.ic_add) to Res.string.main_sell
                    MainDestination.Activity -> (if (active) Res.drawable.ic_notification_filled else Res.drawable.ic_notification) to Res.string.main_activity
                    MainDestination.Profile -> (if (active) Res.drawable.ic_profile_filled else Res.drawable.ic_profile) to Res.string.main_profile
                }

                val color =
                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (destination == MainDestination.Sell) {
                        FilledIconButton(
                            onClick = { eventSink(MainEvent.SelectDestination(destination)) },
                            modifier = Modifier.size(52.dp), shape = CircleShape,
                        ) { BarIcon(icon, label) }
                    } else {
                        IconToggleButton(
                            checked = active,
                            onCheckedChange = { eventSink(MainEvent.SelectDestination(destination)) },
                            modifier = Modifier.size(48.dp),
                            colors = IconButtonDefaults.iconToggleButtonColors(
                                contentColor = color, checkedContentColor = color
                            ),
                        ) { BarIcon(icon, label) }
                    }
                    Text(
                        stringResource(label),
                        style = MaterialTheme.typography.labelSmall,
                        color = color,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
internal fun BarIcon(icon: DrawableResource, label: StringResource) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(label),
        modifier = Modifier.size(26.dp)
    )
}
