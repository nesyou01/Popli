package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.nesyou.popli.ui.core.components.AppIcon
import com.nesyou.popli.ui.home.main.MainDestination
import com.nesyou.popli.ui.home.main.MainEvent
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainBottomBar(
    selected: MainDestination,
    eventSink: (MainEvent) -> Unit
) {
    Box(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp),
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

                val isFloatingAction = destination == MainDestination.Sell


                if (isFloatingAction) {
                    FloatingAction(
                        onClick = {},
                        icon = icon,
                        label = label,
                        active = active,
                        color = color
                    )
                } else {
                    BottomBarItem(
                        onClick = {},
                        icon = icon,
                        label = label,
                        active = active,
                        color = color
                    )
                }
            }
        }
    }
}


@Composable
private fun RowScope.BottomBarItem(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: DrawableResource,
    label: StringResource,
    active: Boolean,
    color: Color
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .weight(1f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppIcon(
            icon = icon,
            label = label,
            tint = color,
            modifier = Modifier.indication(
               interactionSource =  interactionSource,
                indication = ripple(false, radius = 20.dp)
            )
        )

        Spacer(Modifier.height(4.dp))

        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun RowScope.FloatingAction(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: DrawableResource,
    label: StringResource,
    active: Boolean,
    color: Color
) {
    Column(
        modifier = modifier
            .weight(1f)
            .offset(y = (-6).dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier
                .size(45.dp)
                .border(3.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
            shape = CircleShape,
        ) {
            AppIcon(icon, label)
        }

        Spacer(Modifier.height(2.dp))

        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

