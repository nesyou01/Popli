package com.nesyou.popli.ui.activity.activity

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ActivityState(
    val eventSink: (ActivityEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ActivityEvent : CircuitUiEvent
