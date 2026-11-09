package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.support.models.SupportHome
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class HelpSupportState(
    val home: SupportHome? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val eventSink: (HelpSupportEvent) -> Unit,
) : CircuitUiState {
    val email: String? get() = home?.email?.takeIf { it.isNotBlank() }
}

@Immutable
sealed interface HelpSupportEvent : CircuitUiEvent {
    data object Back : HelpSupportEvent
    data object Retry : HelpSupportEvent
    data class OpenTopic(val slug: String) : HelpSupportEvent
}
