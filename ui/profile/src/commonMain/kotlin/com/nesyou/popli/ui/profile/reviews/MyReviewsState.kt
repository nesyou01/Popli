package com.nesyou.popli.ui.profile.reviews

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.models.ImmutableList
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlin.math.roundToInt

@Immutable
data class WrittenReview(
    val id: Long,
    val title: String,
    val seller: String,
    val imageUrl: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String,
)

enum class ReviewFilter {
    All, Positive, Neutral, Negative;

    fun matches(rating: Int): Boolean = when (this) {
        All -> true
        Positive -> rating >= 4
        Neutral -> rating == 3
        Negative -> rating <= 2
    }
}

@Stable
data class MyReviewsState(
    val reviews: ImmutableList<WrittenReview>,
    val filter: ReviewFilter = ReviewFilter.All,
    val pendingDeletion: WrittenReview? = null,
    val eventSink: (MyReviewsEvent) -> Unit,
) : CircuitUiState {
    val filteredReviews: List<WrittenReview> get() = reviews.filter { filter.matches(it.rating) }
    val averageRating: Double get() = if (reviews.isEmpty()) 0.0 else
        (reviews.map { it.rating }.average() * 10).roundToInt() / 10.0
    val positivePercentage: Int get() = if (reviews.isEmpty()) 0 else
        (count(ReviewFilter.Positive) * 100.0 / reviews.size).roundToInt()

    fun count(filter: ReviewFilter): Int = reviews.count { filter.matches(it.rating) }
}

@Immutable
sealed interface MyReviewsEvent : CircuitUiEvent {
    data object Back : MyReviewsEvent
    data object Write : MyReviewsEvent
    data class FilterSelected(val filter: ReviewFilter) : MyReviewsEvent
    data class Edit(val id: Long) : MyReviewsEvent
    data class Delete(val id: Long) : MyReviewsEvent
    data object ConfirmDelete : MyReviewsEvent
    data object DismissDelete : MyReviewsEvent
}
