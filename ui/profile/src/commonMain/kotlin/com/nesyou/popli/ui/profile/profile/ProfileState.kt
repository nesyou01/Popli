package com.nesyou.popli.ui.profile.profile

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ProfileState(
    val eventSink: (ProfileEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ProfileEvent : CircuitUiEvent
