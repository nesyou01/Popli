package com.nesyou.popli.ui.explore

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.explore.models.Explore
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ExploreState(
    val data: Explore? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val query: String = "",
    val selectedCategoryId: String? = null,
    val eventSink: (ExploreEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ExploreEvent : CircuitUiEvent {
    data object Browse : ExploreEvent
    data class OpenAuction(val id: String) : ExploreEvent
    data object Retry : ExploreEvent
    data class Search(val query: String) : ExploreEvent
    data class CategorySelected(val id: String?) : ExploreEvent
}
