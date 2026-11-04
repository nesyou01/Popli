package com.nesyou.popli.ui.common.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.ui.common.validation.ValidationResult

@Composable
fun ColumnScope.FieldError(
    validationResult: ValidationResult?,
    modifier: Modifier = Modifier,
) {
    val error = validationResult?.errorMsg()

    AnimatedVisibility(
        visible = error != null,
        modifier = modifier,
        label = "fieldHint",
    ) {
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
