package com.nesyou.popli.ui.profile.policies

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.policies.models.PolicyDetails
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class PolicyState(
    val title: String,
    val details: PolicyDetails? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val eventSink: (PolicyEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface PolicyEvent : CircuitUiEvent {
    data object Back : PolicyEvent
    data object Retry : PolicyEvent
}
