package com.nesyou.popli.ui.home.main

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Immutable
enum class MainDestination { Home, Explore, Sell, Activity, Profile }

@Stable
data class MainState(
    val destination: MainDestination = MainDestination.Home,
    val eventSink: (MainEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MainEvent : CircuitUiEvent {
    data class SelectDestination(val destination: MainDestination) : MainEvent
    data object Search : MainEvent
    data object Notifications : MainEvent
    data object Cart : MainEvent
}
