package com.nesyou.popli.ui.common.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.error_state_description
import com.nesyou.popli.resources.error_state_illustration
import com.nesyou.popli.resources.error_state_title
import com.nesyou.popli.resources.retry
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ErrorState(
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.error_state_title),
    description: String = stringResource(Res.string.error_state_description),
    actionLabel: String = stringResource(Res.string.retry),
    illustration: DrawableResource = Res.drawable.error_state_illustration,
) {
    EmptyState(
        onRefresh = onRetry,
        modifier = modifier,
        title = title,
        description = description,
        actionLabel = actionLabel,
        illustration = illustration,
    )
}

