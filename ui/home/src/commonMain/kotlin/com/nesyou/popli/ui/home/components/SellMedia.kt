package com.nesyou.popli.ui.home.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.add_photos
import com.nesyou.popli.resources.cover_photo
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_camera
import com.nesyou.popli.resources.ic_trash
import com.nesyou.popli.resources.item_photos
import com.nesyou.popli.resources.photo_count
import com.nesyou.popli.resources.photo_empty
import com.nesyou.popli.resources.photo_number
import com.nesyou.popli.resources.photo_tip
import com.nesyou.popli.resources.remove_photo
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.core.components.ToolbarIconButton
import com.nesyou.popli.ui.core.mutedClickable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellMedia(
    photos: ImmutableList<ListingMedia>,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit
) {
    var selectedPhoto by rememberSaveable { mutableIntStateOf(0) }
    val preview = selectedPhoto.coerceIn(0, (photos.size - 1).coerceAtLeast(0))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(Res.string.item_photos),
                style = MaterialTheme.typography.titleSmall,
            )
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Text(
                    text = stringResource(Res.string.photo_count, photos.size),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().aspectRatio(1.35f),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            if (photos.isNotEmpty()) {
                Box {
                    Crossfade(
                        targetState = photos[preview],
                        animationSpec = tween(180),
                        label = "photoPreview",
                    ) { photo ->
                        AsyncImage(
                            model = photo.bytes,
                            contentDescription =
                                stringResource(Res.string.photo_number, preview + 1),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = .94f),
                    ) {
                        Text(
                            text =
                                stringResource(
                                    if (preview == 0) Res.string.cover_photo
                                    else Res.string.photo_number,
                                    preview + 1,
                                ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    ToolbarIconButton(
                        icon = Res.drawable.ic_trash,
                        label = stringResource(Res.string.remove_photo),
                        overlay = true,
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                        onClick = {
                            selectedPhoto = preview.coerceAtMost((photos.size - 2).coerceAtLeast(0))
                            onRemove(preview)
                        },
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(space = 12.dp, alignment = Alignment.CenterVertically),
                    modifier = Modifier.mutedClickable(onClick = onAdd)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_camera),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(Res.string.photo_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(items = photos) { index, photo ->
                Surface(
                    onClick = { selectedPhoto = index },
                    modifier =
                        Modifier
                            .animateItem()
                            .size(68.dp)
                            .semantics {
                                role = Role.Tab
                                selected = preview == index
                            },
                    shape = MaterialTheme.shapes.small,
                    border =
                        BorderStroke(
                            width = if (preview == index) 2.dp else 1.dp,
                            color =
                                if (preview == index) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                        ),
                ) {
                    AsyncImage(
                        model = photo.bytes,
                        contentDescription = stringResource(Res.string.photo_number, index + 1),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            if (photos.size < 10) {
                item(key = "addPhoto") {
                    Surface(
                        onClick = onAdd,
                        modifier = Modifier.animateItem().size(68.dp),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .35f),
                        border =
                            BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            ),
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
            }
        }

        Text(
            text = stringResource(Res.string.photo_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
