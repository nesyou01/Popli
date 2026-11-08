package com.nesyou.popli.ui.profile.reviews

import com.nesyou.popli.domain.models.ImmutableList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MyReviewsStateTest {
    @Test
    fun statisticsAndFiltersUseAllReviews() {
        val reviews = ImmutableList(review(id = 1, rating = 5), review(id = 2, rating = 4),
            review(id = 3, rating = 3), review(id = 4, rating = 1))
        val state = MyReviewsState(reviews = reviews, filter = ReviewFilter.Positive, eventSink = {})
        assertEquals(listOf(1L, 2L), state.filteredReviews.map { it.id })
        assertEquals(4, state.count(ReviewFilter.All))
        assertEquals(2, state.count(ReviewFilter.Positive))
        assertEquals(1, state.count(ReviewFilter.Neutral))
        assertEquals(1, state.count(ReviewFilter.Negative))
        assertEquals(3.3, state.averageRating)
        assertEquals(50, state.positivePercentage)
    }

    @Test
    fun emptyReviewsHaveZeroStatisticsAndNoVisibleRows() {
        val state = MyReviewsState(reviews = ImmutableList(), eventSink = {})
        assertEquals(0.0, state.averageRating)
        assertEquals(0, state.positivePercentage)
        assertTrue(state.filteredReviews.isEmpty())
    }

    private fun review(id: Long, rating: Int) = WrittenReview(
        id = id, title = "Product", seller = "Seller", imageUrl = "https://example.com/product.jpg",
        rating = rating, comment = "Sample review", dateLabel = "Nov 4, 2026",
    )
}
