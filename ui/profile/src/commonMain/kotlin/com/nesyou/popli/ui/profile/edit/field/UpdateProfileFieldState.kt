package com.nesyou.popli.ui.profile.edit.field

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.ui.navigation.ProfileField
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class UpdateProfileFieldState(
    val field: ProfileField,
    val value: String,
    val canSave: Boolean,
    val oldPassword: String,
    val confirmation: String,
    val oldPasswordError: Boolean,
    val confirmationError: Boolean,
    val unchangedPasswordError: Boolean,
    val eventSink: (UpdateProfileFieldEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface UpdateProfileFieldEvent : CircuitUiEvent {
    data object Back : UpdateProfileFieldEvent
    data object Save : UpdateProfileFieldEvent
    data class OldPasswordChanged(val value: String) : UpdateProfileFieldEvent
    data class ConfirmationChanged(val value: String) : UpdateProfileFieldEvent
    data class ValueChanged(val value: String) : UpdateProfileFieldEvent
}
