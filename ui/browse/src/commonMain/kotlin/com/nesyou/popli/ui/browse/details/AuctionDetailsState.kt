package com.nesyou.popli.ui.browse.details

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class AuctionDetailsState(
    val currentBid: Int,
    val bidCount: Int,
    val favorite: Boolean,
    val maxBid: Int?,
    val endsAt: String,
    val eventSink: (AuctionDetailsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface AuctionDetailsEvent : CircuitUiEvent {
    data object Back : AuctionDetailsEvent

    data object ToggleFavorite : AuctionDetailsEvent

    data class PlaceBid(val amount: Int) : AuctionDetailsEvent

    data class SetMaxBid(val amount: Int) : AuctionDetailsEvent
}
