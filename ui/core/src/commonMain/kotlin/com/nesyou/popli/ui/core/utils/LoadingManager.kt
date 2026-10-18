package com.nesyou.popli.ui.core.utils

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager

//
// Created by Youness Lagmah on 10/17/26.
//

class LoadingManager {

    var isLoading by mutableStateOf(false)
        private set


    suspend fun withLoading(block: suspend () -> Unit) {
        isLoading = true

        try {
            block()
        } finally {
            isLoading = false
        }
    }

}


@Composable
fun rememberLoadingManger() =
    remember { LoadingManager() }


@Composable
fun LoadingOverlay(
    loadingManager: LoadingManager
) {
    if (!loadingManager.isLoading)
        return

    val focusManager = LocalFocusManager.current

    SideEffect { focusManager.clearFocus(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = null,
                indication = null
            ) { }
    )
}


val LocalLoadingManager =
    staticCompositionLocalOf<LoadingManager> { error("LoadingManager must be provided") }


val currentLoadingManager: LoadingManager
    @Composable
    @ReadOnlyComposable
    get() = LocalLoadingManager.current
