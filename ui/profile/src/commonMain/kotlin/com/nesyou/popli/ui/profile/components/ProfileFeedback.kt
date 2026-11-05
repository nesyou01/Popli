package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.common.components.ErrorState

@Composable
internal fun ProfileError(onRetry: () -> Unit) {
    ErrorState(onRetry = onRetry)
}
