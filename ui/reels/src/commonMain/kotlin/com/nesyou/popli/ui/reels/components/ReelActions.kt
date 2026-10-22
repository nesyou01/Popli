package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.comments
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_message_circle
import com.nesyou.popli.resources.ic_more_horizontal
import com.nesyou.popli.resources.ic_share
import com.nesyou.popli.resources.like
import com.nesyou.popli.resources.share
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelActions(
    avatarUrl: String?,
    liked: Boolean,
    likeCount: Long,
    commentCount: Long,
    shareCount: Long,
    likeEnabled: Boolean,
    shareEnabled: Boolean,
    onLike: () -> Unit,
    onMore: () -> Unit,
    onComments: () -> Unit,
    onShare: () -> Unit,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AsyncImage(
                model = avatarUrl,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, LocalContentColor.current, CircleShape)
            )

            ReelAction(
                icon = Res.drawable.ic_heart,
                label = Res.string.like,
                count = likeCount,
                enabled = likeEnabled,
                onClick = onLike,
            )

            ReelAction(
                icon = Res.drawable.ic_message_circle,
                label = Res.string.comments,
                count = commentCount,
                onClick = onComments,
            )

            ReelAction(
                icon = Res.drawable.ic_share,
                label = Res.string.share,
                count = shareCount,
                enabled = shareEnabled,
                onClick = onShare,
            )

            ReelAction(
                icon = Res.drawable.ic_more_horizontal,
                label = Res.string.share,
                enabled = shareEnabled,
                onClick = onMore,
            )
        }
    }
}

@Composable
private fun ReelAction(
    icon: DrawableResource,
    label: StringResource,
    count: Long? = null,
    tint: Color = LocalContentColor.current,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = stringResource(label),
                tint = tint.copy(alpha = if (enabled) 1f else .4f),
                modifier = Modifier.size(28.dp),
            )
        }

        if (count != null) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
