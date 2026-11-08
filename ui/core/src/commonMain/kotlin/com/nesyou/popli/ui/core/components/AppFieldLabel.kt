package com.nesyou.popli.ui.core.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AppFieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    required: Boolean = true,
) {
    Text(
        text = if (required) "$text *" else text,
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
    )
}
