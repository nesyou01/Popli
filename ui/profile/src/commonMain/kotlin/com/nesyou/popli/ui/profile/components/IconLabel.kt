package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun IconLabel(
    icon: DrawableResource,
    label: StringResource,
    size: Dp = 22.dp,
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(label),
        modifier = Modifier.size(size),
        tint = tint
    )
}
