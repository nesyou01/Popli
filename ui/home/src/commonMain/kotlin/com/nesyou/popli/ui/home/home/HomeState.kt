package com.nesyou.popli.ui.home.home

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.models.ImmutableList
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class HomeState(
    val data: Home? = null,
    val categories: ImmutableList<Category> = ImmutableList(),
    val selectedCategoryId: Long? = null,
    val isLoadingHome: Boolean = true,
    val isLoadingCategories: Boolean = true,
    val hasError: Boolean = false,
    val eventSink: (HomeEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface HomeEvent : CircuitUiEvent {
    data class CategorySelected(val id: Long?) : HomeEvent

    data class SeeAllAuctions(val feed: AuctionFeed, val name: String) : HomeEvent
    data class OpenAuction(val id: Long) : HomeEvent
    data object Retry : HomeEvent
}
