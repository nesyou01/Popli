package com.nesyou.popli.ui.auth.welcome

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.ui.auth.oauth.OAuthEvent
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
    data class OnOAuthEvent(val event: OAuthEvent) : WelcomeEvent
    data object ContinueWithEmail : WelcomeEvent
    data object LogIn : WelcomeEvent
}
