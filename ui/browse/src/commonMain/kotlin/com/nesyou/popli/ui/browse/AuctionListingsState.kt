package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.compose.LazyPagingItems
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.ui.browse.components.AuctionFilterSelection
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
class AuctionListingsState(
    val auctions: LazyPagingItems<Auction>,
    val query: String,
    val sort: Int,
    val filters: AuctionFilterSelection,
    val eventSink: (AuctionListingsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface AuctionListingsEvent : CircuitUiEvent {
    data class QueryChanged(val query: String) : AuctionListingsEvent
    data class SortChanged(val sort: Int) : AuctionListingsEvent
    data class FiltersChanged(val filters: AuctionFilterSelection) : AuctionListingsEvent
    data object Back : AuctionListingsEvent
}
