package com.nesyou.popli.ui.profile.edit

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class EditProfileState(
    val name: String,
    val username: String,
    val phone: String,
    val about: String,
    val email: String,
    val password: String,
    val alternateAvatar: Boolean,
    val showSaved: Boolean,
    val eventSink: (EditProfileEvent) -> Unit,
) : CircuitUiState

enum class ProfileField { Name, Username, Phone, About, Email, Password }

@Immutable
sealed interface EditProfileEvent : CircuitUiEvent {
    data object Back : EditProfileEvent
    data object ChangePhoto : EditProfileEvent
    data object Save : EditProfileEvent
    data object DismissSaved : EditProfileEvent
    data class Update(val field: ProfileField, val value: String) : EditProfileEvent
}
