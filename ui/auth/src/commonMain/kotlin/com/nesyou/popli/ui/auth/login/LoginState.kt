package com.nesyou.popli.ui.auth.login

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

//
// Created by Youness Lagmah on 9/9/26.
//

@Stable
data class LoginState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val eventSink: (LoginEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface LoginEvent : CircuitUiEvent {

    data object BackClicked : LoginEvent
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data object ForgotPasswordClicked : LoginEvent
    data object LoginClicked : LoginEvent
    data object AppleClicked : LoginEvent
    data object GoogleClicked : LoginEvent
    data object FacebookClicked : LoginEvent
    data object SignUpClicked : LoginEvent

}
