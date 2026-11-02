package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.add_photos
import com.nesyou.popli.resources.add_video
import com.nesyou.popli.resources.demo_video_added
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_camera
import com.nesyou.popli.resources.ic_clapperboard
import com.nesyou.popli.resources.photo_limit
import com.nesyou.popli.resources.video_limit
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellMedia(
    photos: Int,
    video: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onVideo: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(184.dp),
        ) {
            Surface(
                modifier = Modifier.weight(1.7f).fillMaxHeight(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Box {
                    if (photos > 0)
                        AsyncImage(
                            model = sellDemoPhotos.first(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                    if (photos > 0)
                        FilledTonalIconButton(
                            onClick = onRemove,
                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(32.dp),
                        ) {
                            Text(text = "×", style = MaterialTheme.typography.titleLarge)
                        }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MediaAction(
                    icon = Res.drawable.ic_camera,
                    title = Res.string.add_photos,
                    subtitle = Res.string.photo_limit,
                    onClick = onAdd,
                    modifier = Modifier.weight(1f),
                )
                MediaAction(
                    icon = Res.drawable.ic_clapperboard,
                    title = if (video) Res.string.demo_video_added else Res.string.add_video,
                    subtitle = Res.string.video_limit,
                    onClick = onVideo,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(minOf(photos - 1, 3).coerceAtLeast(0)) { index ->
                AsyncImage(
                    model = sellDemoPhotos[index + 1],
                    contentDescription = null,
                    modifier = Modifier.weight(1f).height(64.dp).clip(MaterialTheme.shapes.small),
                )
            }
            Surface(
                onClick = onAdd,
                modifier = Modifier.weight(1f).height(64.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .35f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_add),
                        contentDescription = stringResource(Res.string.add_photos),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        if (photos > 4) Text(text = "$photos / 10", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun MediaAction(
    icon: DrawableResource,
    title: StringResource,
    subtitle: StringResource,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .15f),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(text = stringResource(title), style = MaterialTheme.typography.labelMedium)
            Text(
                text = stringResource(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
