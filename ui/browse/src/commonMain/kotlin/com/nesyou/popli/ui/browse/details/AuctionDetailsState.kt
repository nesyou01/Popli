package com.nesyou.popli.ui.browse.details

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.discussions.models.ProductQuestion
import com.nesyou.popli.domain.models.ImmutableList
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class AuctionDetailsState(
    val auction: AuctionDetails?,
    val isLoading: Boolean,
    val error: String?,
    val isUpdatingFavorite: Boolean,
    val questions: ImmutableList<ProductQuestion>,
    val isLoadingQuestions: Boolean,
    val questionsError: String?,
    val hasMoreQuestions: Boolean,
    val eventSink: (AuctionDetailsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface AuctionDetailsEvent : CircuitUiEvent {
    data object Back : AuctionDetailsEvent
    data object Retry : AuctionDetailsEvent
    data object ToggleFavorite : AuctionDetailsEvent
    data object LoadQuestions : AuctionDetailsEvent
}
