package com.nesyou.popli.ui.auth.welcome

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

//
// Created by Youness Lagmah on 9/9/26.
//

@Stable
data class WelcomeState(
    val eventSink: (WelcomeEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface WelcomeEvent : CircuitUiEvent {
    data object ContinueWithApple : WelcomeEvent
    data object ContinueWithGoogle : WelcomeEvent
    data object ContinueWithFacebook : WelcomeEvent
    data object ContinueWithEmail : WelcomeEvent
    data object LogIn : WelcomeEvent
}
