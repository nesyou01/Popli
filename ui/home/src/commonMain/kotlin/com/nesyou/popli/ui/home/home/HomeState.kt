package com.nesyou.popli.ui.home.home

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.data.home.responses.CategoryResponse
import com.nesyou.popli.data.home.responses.HomeResponse
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class HomeState(
    val categories: List<CategoryResponse> = emptyList(),
    val data: HomeResponse? = null,
    val selectedCategoryId: Long? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val eventSink: (HomeEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface HomeEvent : CircuitUiEvent {
    data class CategorySelected(val id: Long?) : HomeEvent
    data object Retry : HomeEvent
}
