package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.compose.LazyPagingItems
import com.nesyou.popli.domain.home.models.Auction
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
class AuctionListingsState(
    val auctions: LazyPagingItems<Auction>,
    val eventSink: (AuctionListingsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface AuctionListingsEvent : CircuitUiEvent {
    data object Back : AuctionListingsEvent
}
