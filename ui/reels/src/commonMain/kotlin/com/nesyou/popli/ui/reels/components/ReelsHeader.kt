package com.nesyou.popli.ui.reels.components

import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.cart
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.resources.notifications
import com.nesyou.popli.resources.reels
import com.nesyou.popli.ui.core.components.AppIcon
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelsHeader() {
    TopAppBar(
        title = {
            Text(
                stringResource(Res.string.reels),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        actions = {
            IconButton(
                onClick = { }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_notification,
                    label = Res.string.notifications
                )
            }

            IconButton(
                onClick = {  }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_cart,
                    label = Res.string.cart
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            titleContentColor = LocalContentColor.current,
            actionIconContentColor = LocalContentColor.current,
            containerColor = Color.Transparent
        ),
    )
}
