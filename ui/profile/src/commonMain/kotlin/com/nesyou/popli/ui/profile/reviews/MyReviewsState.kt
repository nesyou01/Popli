package com.nesyou.popli.ui.profile.reviews

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.PagingData
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.coroutines.flow.Flow

@Stable
class MyReviewsState(
    val items: Flow<PagingData<MyReview>>,
    val filter: MyReviewsFilter = MyReviewsFilter.All,
    val summary: MyReviewsSummary? = null,
    val isLoadingSummary: Boolean = true,
    val summaryError: Boolean = false,
    val eventSink: (MyReviewsEvent) -> Unit,
) : CircuitUiState {
    fun count(filter: MyReviewsFilter): Long = when (filter) {
        MyReviewsFilter.All -> summary?.counts?.all
        MyReviewsFilter.Positive -> summary?.counts?.positive
        MyReviewsFilter.Neutral -> summary?.counts?.neutral
        MyReviewsFilter.Negative -> summary?.counts?.negative
    } ?: 0
}

@Immutable
sealed interface MyReviewsEvent : CircuitUiEvent {
    data object Back : MyReviewsEvent
    data object RefreshSummary : MyReviewsEvent
    data class FilterSelected(val filter: MyReviewsFilter) : MyReviewsEvent
}
