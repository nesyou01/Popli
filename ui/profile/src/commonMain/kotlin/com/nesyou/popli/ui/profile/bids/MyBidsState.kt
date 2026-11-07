package com.nesyou.popli.ui.profile.bids

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.favorites.models.Favorite
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

//
// Created by Youness Lagmah on 11/7/26.
//

@Stable
data class MyBidsState(
    val items: List<Favorite>,
    val selectedFilter: Int,
    val selectedItem: Favorite?,
    val eventSink: (MyBidsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MyBidsEvent : CircuitUiEvent {
    data object Back : MyBidsEvent
    data class Filter(val index: Int) : MyBidsEvent
    data class Inspect(val item: Favorite?) : MyBidsEvent
}