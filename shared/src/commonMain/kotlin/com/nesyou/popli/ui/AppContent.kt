package com.nesyou.popli.ui

import androidx.compose.runtime.Composable

interface AppContent {

    @Composable
    operator fun invoke()

}