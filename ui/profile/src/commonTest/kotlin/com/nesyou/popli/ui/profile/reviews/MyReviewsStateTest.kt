package com.nesyou.popli.ui.profile.reviews

import androidx.paging.PagingData
import com.nesyou.popli.domain.user.models.MyReviewCounts
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MyReviewsStateTest {
    @Test
    fun tabCountsUseServerSummaryEvenWithoutLoadedRows() {
        val state = MyReviewsState(
            items = flowOf(PagingData.empty()),
            filter = MyReviewsFilter.Positive,
            summary = MyReviewsSummary(
                total = 104,
                averageRating = 4.2,
                positivePercentage = 66.7,
                counts = MyReviewCounts(all = 104, positive = 70, neutral = 30, negative = 4),
            ),
            eventSink = {},
        )
        assertEquals(104L, state.count(MyReviewsFilter.All))
        assertEquals(70L, state.count(MyReviewsFilter.Positive))
        assertEquals(30L, state.count(MyReviewsFilter.Neutral))
        assertEquals(4L, state.count(MyReviewsFilter.Negative))
        assertEquals(4.2, state.summary?.averageRating)
        assertEquals(66.7, state.summary?.positivePercentage)
    }

    @Test
    fun unloadedSummaryDoesNotInventAnAverage() {
        val state = MyReviewsState(items = flowOf(PagingData.empty()), eventSink = {})
        assertNull(state.summary)
        assertEquals(0L, state.count(MyReviewsFilter.All))
    }
}
