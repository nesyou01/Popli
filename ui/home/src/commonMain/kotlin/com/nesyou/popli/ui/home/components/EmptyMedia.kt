package com.nesyou.popli.ui.home.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun EmptyMedia(modifier: Modifier) {
    Surface(modifier, color = MaterialTheme.colorScheme.surfaceContainerHigh) {}
}
