package com.nesyou.popli.ui.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppTextField(
    label: StringResource,
    state: TextFieldState,
    hint: StringResource,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    limit: Int? = null,
    multiline: Boolean = false,
    withHeight: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AppFieldLabel(
            text = stringResource(label),
        )

        OutlinedTextField(
            state = state,
            placeholder = {
                Text(stringResource(hint))
            },
            isError = isError,
            leadingIcon = leadingIcon,
            contentPadding = OutlinedTextFieldDefaults.contentPaddingWithoutLabel(
                start = 0.0.dp
            ),
            inputTransformation = limit?.let { InputTransformation.maxLength(it) },
            modifier = Modifier.fillMaxWidth()
                .then(if (multiline && withHeight) Modifier.height(112.dp) else Modifier),
            lineLimits = if (multiline) TextFieldLineLimits.MultiLine() else TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.small,
            keyboardOptions = keyboardOptions,
            trailingIcon = trailingIcon ?: if (limit != null) {
                {
                    Text(
                        text = "${state.text.length}/$limit",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        supportingContent?.invoke(this)
    }
}

@Composable
fun AppTextField(
    label: StringResource,
    value: String,
    onValueChange: (String) -> Unit,
    hint: StringResource,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    multiline: Boolean = false,
    withHeight: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    supportingContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AppFieldLabel(text = stringResource(label))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(stringResource(hint)) },
            modifier = Modifier.fillMaxWidth()
                .then(if (multiline && withHeight) Modifier.height(112.dp) else Modifier),
            isError = isError,
            singleLine = !multiline,
            shape = MaterialTheme.shapes.small,
            keyboardOptions = keyboardOptions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        supportingContent?.invoke(this)
    }
}
