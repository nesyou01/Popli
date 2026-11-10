package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.confirm_password_label
import com.nesyou.popli.resources.ic_lock
import com.nesyou.popli.resources.new_password
import com.nesyou.popli.resources.new_password_must_differ
import com.nesyou.popli.resources.old_password
import com.nesyou.popli.resources.old_password_incorrect
import com.nesyou.popli.resources.password_do_not_match
import com.nesyou.popli.resources.password_placeholder
import com.nesyou.popli.ui.core.components.AppTextField
import com.nesyou.popli.ui.profile.edit.field.UpdateProfileFieldEvent
import com.nesyou.popli.ui.profile.edit.field.UpdateProfileFieldState
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PasswordChangeFields(
    state: UpdateProfileFieldState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        PasswordChangeInput(
            label = Res.string.old_password,
            value = state.oldPassword,
            onValueChange = { state.eventSink(UpdateProfileFieldEvent.OldPasswordChanged(it)) },
            error = if (state.oldPasswordError) Res.string.old_password_incorrect else null,
        )
        PasswordChangeInput(
            label = Res.string.new_password,
            value = state.value,
            onValueChange = { state.eventSink(UpdateProfileFieldEvent.ValueChanged(it)) },
            error = if (state.unchangedPasswordError) Res.string.new_password_must_differ else null,
        )
        PasswordChangeInput(
            label = Res.string.confirm_password_label,
            value = state.confirmation,
            onValueChange = { state.eventSink(UpdateProfileFieldEvent.ConfirmationChanged(it)) },
            error = if (state.confirmationError) Res.string.password_do_not_match else null,
        )
    }
}

@Composable
private fun PasswordChangeInput(
    label: StringResource,
    value: String,
    onValueChange: (String) -> Unit,
    error: StringResource?,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        hint = Res.string.password_placeholder,
        leadingIcon = { Icon(painter = painterResource(Res.drawable.ic_lock), contentDescription = null) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        isError = error != null,
        supportingContent = error?.let { message ->
            {
                Text(
                    text = stringResource(message),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
    )
}
