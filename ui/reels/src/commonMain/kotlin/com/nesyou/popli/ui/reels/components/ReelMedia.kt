package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.nesyou.popli.ui.core.components.AsyncImage

@Composable
internal fun ReelBackground(thumbnailUrl: String?) {
    val colors = MaterialTheme.colorScheme

    AsyncImage(
        model = thumbnailUrl,
        modifier = Modifier.fillMaxSize()
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.scrim.copy(alpha = .6f),
                        Color.Transparent,
                        colors.scrim.copy(alpha = .85f),
                    )
                )
            )
    )
}
