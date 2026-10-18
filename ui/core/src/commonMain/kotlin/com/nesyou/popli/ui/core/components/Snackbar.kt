package com.nesyou.popli.ui.core.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp


@Composable
fun AppSnackbarHost(hostState: SnackbarHostState = LocalSnackbarHostState.current) {
    SnackbarHost(
        hostState = hostState,
        modifier = Modifier.fillMaxSize()
    ) {
        AppSnackbar(snackbarData = it)
    }
}

@Composable
fun AppSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 75.dp)
            .fillMaxWidth()
    ) {
        Surface(
            modifier = modifier
                .widthIn(max = 300.dp),
            shape = MaterialTheme.shapes.extraSmall,
            color = MaterialTheme.colorScheme.inverseSurface.copy(0.9F)
        ) {
            Text(
                snackbarData.visuals.message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                color = MaterialTheme.colorScheme.inverseOnSurface
            )
        }
    }
}

val LocalSnackbarHostState =
    staticCompositionLocalOf<SnackbarHostState> { error("SnackbarHostState must be provided") }
