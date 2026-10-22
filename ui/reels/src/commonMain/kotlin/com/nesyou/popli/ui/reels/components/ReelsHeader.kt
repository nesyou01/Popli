package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.cart
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.resources.ic_search
import com.nesyou.popli.resources.notifications
import com.nesyou.popli.resources.reels
import com.nesyou.popli.resources.search
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelsHeader(onAction: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(Res.string.reels), style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
        HeaderAction(Res.drawable.ic_search, Res.string.search) { onAction(it) }
        HeaderAction(Res.drawable.ic_notification, Res.string.notifications) { onAction(it) }
        HeaderAction(Res.drawable.ic_cart, Res.string.cart) { onAction(it) }
    }
}

@Composable
private fun HeaderAction(icon: DrawableResource, label: StringResource, onClick: (String) -> Unit) {
    val title = stringResource(label)
    IconButton(onClick = { onClick(title) }) {
        Icon(painterResource(icon), title)
    }
}
