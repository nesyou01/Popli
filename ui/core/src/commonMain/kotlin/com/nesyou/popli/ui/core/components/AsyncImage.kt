package com.nesyou.popli.ui.core.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale

@Composable
@NonRestartableComposable
fun AsyncImage(
    model: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    colorFilter: ColorFilter? = null,
    contentScale: ContentScale = ContentScale.Crop,
    onLoadingStateChanged: (Boolean) -> Unit = {},
) =
    coil3.compose.AsyncImage(
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        model = model,
        colorFilter = colorFilter,
        onLoading = { onLoadingStateChanged(true) },
        onSuccess = { onLoadingStateChanged(false) },
        onError = { onLoadingStateChanged(false) },
    )
