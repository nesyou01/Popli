package com.nesyou.popli.ui.explore.explore

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ExploreState(
    val eventSink: (ExploreEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ExploreEvent : CircuitUiEvent
