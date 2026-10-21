package com.nesyou.popli.ui.explore

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ExploreState(
    val isLoading: Boolean = false,
    val query: String = "",
    val selectedCategoryId: Long? = null,
    val eventSink: (ExploreEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ExploreEvent : CircuitUiEvent {
    data class Search(val query: String) : ExploreEvent
    data class CategorySelected(val id: Long?) : ExploreEvent
}
