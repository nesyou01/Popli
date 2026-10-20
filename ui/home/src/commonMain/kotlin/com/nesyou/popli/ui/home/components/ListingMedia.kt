package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.nesyou.popli.ui.core.components.AsyncImage

@Composable
internal fun ListingMedia(url: String?, modifier: Modifier = Modifier) {
    androidx.compose.material3.Surface(modifier = modifier, color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh) {
        AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}
