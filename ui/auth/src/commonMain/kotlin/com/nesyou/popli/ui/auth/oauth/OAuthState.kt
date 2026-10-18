package com.nesyou.popli.ui.auth.oauth

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.subcircuit.SubCircuitOuterEvent
import com.slack.circuit.subcircuit.SubCircuitUiEvent
import com.slack.circuit.subcircuit.SubCircuitUiState
import com.slack.circuit.subcircuit.SubScreen

internal data class OAuthSubScreen(
    val layout: OAuthLayout = OAuthLayout.Row,
) : SubScreen<OAuthEvent>

internal enum class OAuthLayout {
    Row,
    Column,
}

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
