package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_pause
import com.nesyou.popli.resources.ic_play
import com.nesyou.popli.resources.pause_preview
import com.nesyou.popli.resources.play_preview
import com.nesyou.popli.resources.sneaker_reel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelBackground() {
    val colors = MaterialTheme.colorScheme
    Image(
        painter = painterResource(Res.drawable.sneaker_reel),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
                    colors.scrim.copy(alpha = .6f), colors.scrim.copy(alpha = .05f), colors.scrim.copy(alpha = .85f)
    ))))
}

@Composable
internal fun ReelPreviewButton(previewing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(64.dp),
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.scrim.copy(alpha = .3f), contentColor = colors.surface)
    ) {
        Icon(painterResource(if (previewing) Res.drawable.ic_pause else Res.drawable.ic_play), stringResource(if (previewing) Res.string.pause_preview else Res.string.play_preview), modifier = Modifier.size(32.dp))
    }
}

@Composable
internal fun ReelProgress(selectedTab: Int) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(6) { index ->
            Box(Modifier.weight(1f).height(3.dp).clip(CircleShape).background(colors.surface.copy(alpha = if (index == selectedTab) 1f else .3f)))
        }
    }
}
