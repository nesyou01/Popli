package com.nesyou.popli.ui.profile.policies

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.policies.models.Policy
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class TermsPoliciesState(
    val policies: ImmutableList<Policy>?,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val eventSink: (TermsPoliciesEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface TermsPoliciesEvent : CircuitUiEvent {
    data object Back : TermsPoliciesEvent
    data object Retry : TermsPoliciesEvent
    data class OpenPolicy(val id: Long) : TermsPoliciesEvent
}
