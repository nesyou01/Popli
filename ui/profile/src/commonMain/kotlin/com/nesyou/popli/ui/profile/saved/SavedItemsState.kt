package com.nesyou.popli.ui.profile.saved

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.PagingData
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.domain.favorites.models.FavoriteCounts
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.coroutines.flow.Flow

@Stable
class SavedItemsState(
    val items: Flow<PagingData<Favorite>>,
    val filter: FavoritesFilter,
    val counts: FavoriteCounts,
    val removing: Set<String>,
    val error: String?,
    val eventSink: (SavedItemsEvent) -> Unit,
) : CircuitUiState

internal val Favorite.savedKey: String get() = "${type.name}:$id"

@Immutable
sealed interface SavedItemsEvent : CircuitUiEvent {
    data object Back : SavedItemsEvent
    data object DismissError : SavedItemsEvent
    data class Filter(val value: FavoritesFilter) : SavedItemsEvent
    data class Remove(val item: Favorite) : SavedItemsEvent
    data class Action(val item: Favorite) : SavedItemsEvent
}
