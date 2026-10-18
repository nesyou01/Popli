package com.nesyou.popli.ui.auth.oauth

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.subcircuit.SubCircuitOuterEvent
import com.slack.circuit.subcircuit.SubCircuitUiEvent
import com.slack.circuit.subcircuit.SubCircuitUiState
import com.slack.circuit.subcircuit.SubScreen

internal data object OAuthSubScreen : SubScreen<OAuthEvent>

@Stable
data class OAuthState(
    val eventSink: (OAuthUiEvent) -> Unit,
) : SubCircuitUiState

@Immutable
sealed interface OAuthUiEvent : SubCircuitUiEvent {
    data object AppleClicked : OAuthUiEvent
    data object GoogleClicked : OAuthUiEvent
    data object FacebookClicked : OAuthUiEvent
}

@Immutable
sealed interface OAuthEvent : SubCircuitOuterEvent {

}
