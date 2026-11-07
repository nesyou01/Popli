package com.nesyou.popli.ui.profile.bids

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.PagingData
import com.nesyou.popli.domain.user.models.BidCounts
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.ProfileListing
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.coroutines.flow.Flow

@Stable
class MyBidsState(
    val items: Flow<PagingData<ProfileListing>>,
    val filter: BidsFilter,
    val counts: BidCounts,
    val eventSink: (MyBidsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface MyBidsEvent : CircuitUiEvent {
    data object Back : MyBidsEvent
    data class Filter(val value: BidsFilter) : MyBidsEvent
    data class Action(val item: ProfileListing) : MyBidsEvent
}
