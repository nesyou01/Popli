package com.nesyou.popli.ui.core.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

@Composable
actual fun StatusBarStyle(darkIcons: Boolean, defaultOnExit: Boolean) {
    val context = LocalContext.current

    SideEffect {
        val window = (context as? Activity)?.window
            ?: return@SideEffect

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = darkIcons == true
    }


    if (defaultOnExit) {
        DisposableEffect(Unit) {
            onDispose {
                val window = (context as? Activity)?.window
                    ?: return@onDispose

                WindowCompat.getInsetsController(window, window.decorView)
                    .isAppearanceLightStatusBars = true
            }
        }
    }
}
