package com.nesyou.popli.ui.auth.register

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.ui.auth.oauth.OAuthEvent
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

//
// Created by Youness Lagmah on 9/9/26.
//

@Stable
data class RegisterState(
    val email: String = "",
    val fullName: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isPasswordVisible: Boolean = false,
    val isPasswordConfirmationVisible: Boolean = false,
    val isLoading: Boolean = false,
    val eventSink: (RegisterEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface RegisterEvent : CircuitUiEvent {

    data class OnOAuthEvent(val event: OAuthEvent) : RegisterEvent

    data class EmailChanged(val value: String) : RegisterEvent
    data class FullNameChanged(val value: String) : RegisterEvent
    data class PasswordChanged(val value: String) : RegisterEvent
    data class PasswordConfirmationChanged(val value: String) : RegisterEvent
    data object TogglePasswordVisibility : RegisterEvent

    data object TogglePasswordConfirmationVisibility : RegisterEvent
    data object ContinueClicked : RegisterEvent
    data object BackClicked : RegisterEvent
    data object TermsClicked : RegisterEvent
    data object PrivacyClicked : RegisterEvent

}
