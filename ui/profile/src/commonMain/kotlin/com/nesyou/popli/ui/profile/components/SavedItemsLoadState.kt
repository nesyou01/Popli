package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.saved_load_failed
import com.nesyou.popli.ui.common.components.ErrorState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedItemsLoadState(
    isLoading: Boolean,
    isError: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        isLoading -> SavedItemSkeleton(modifier = modifier)
        isError -> ErrorState(
            onRetry = onRetry,
            modifier = modifier,
            description = stringResource(Res.string.saved_load_failed),
        )
    }
}
