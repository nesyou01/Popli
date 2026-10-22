package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.comments
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_message_circle
import com.nesyou.popli.resources.ic_share
import com.nesyou.popli.resources.like
import com.nesyou.popli.resources.share
import com.nesyou.popli.resources.sneaker_reel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelActions(liked: Boolean, onLike: () -> Unit, onMessage: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Image(painterResource(Res.drawable.sneaker_reel), null, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp).clip(CircleShape))
        ReelAction(Res.drawable.ic_heart, Res.string.like, if (liked) "1.3K" else "1.2K", if (liked) colors.tertiary else colors.surface) { onLike() }
        val comments = stringResource(Res.string.comments)
        ReelAction(Res.drawable.ic_message_circle, Res.string.comments, "48", colors.surface) { onMessage(comments) }
        val share = stringResource(Res.string.share)
        ReelAction(Res.drawable.ic_share, Res.string.share, "32", colors.surface) { onMessage(share) }
    }
}

@Composable
private fun ReelAction(icon: DrawableResource, label: StringResource, count: String, tint: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) {
            Icon(painterResource(icon), stringResource(label), tint = tint, modifier = Modifier.size(28.dp))
        }
        Text(count, style = MaterialTheme.typography.labelMedium)
    }
}
