package com.nesyou.popli.ui.common.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.ui.common.validation.ValidationResult

@Composable
fun FieldHint(
    validationResult: ValidationResult?,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    val error = validationResult?.errorMsg()
    val text = error ?: hint ?: return

    Text(
        text = text,
        modifier = modifier,
        color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
    )
}
