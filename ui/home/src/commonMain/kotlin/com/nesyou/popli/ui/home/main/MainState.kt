package com.nesyou.popli.ui.home.main

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.foundation.NavEvent
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.Screen

@Stable
data class MainState(
    val mainScreen: Screen,
    val eventSink: (MainEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MainEvent : CircuitUiEvent {

    data class ChangeMainScreen(val screen: Screen) : MainEvent
    data object Search : MainEvent
    data object Notifications : MainEvent
    data object Cart : MainEvent

    data class OnNavEvent(val navEvent: NavEvent) : MainEvent
}
