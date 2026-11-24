package com.nesyou.popli.ui.profile.reviews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.paging.LoadState
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.user.paging.MyReviewsPager
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewCounts
import com.nesyou.popli.domain.user.models.MyReviewProduct
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import com.nesyou.popli.domain.user.models.ReviewUser
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MyReviewsPresenterTest {
    private lateinit var paging: PagingDataPresenter<MyReview>

    @BeforeTest
    fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun loadsRealReviewsAndServerSummaryThenChangesServerFilter() = runTest {
        val repository = ReviewsRepository()
        presenter(repository).test {
            val loaded = awaitState { it.summary?.total == 3L }
            runCurrent()
            assertEquals(2, paging.size)
            assertEquals("Product 1", paging.peek(0)?.product?.title)
            assertEquals(3L, loaded.count(MyReviewsFilter.All))
            assertEquals(66.7, loaded.summary?.positivePercentage)
            loaded.eventSink(MyReviewsEvent.FilterSelected(MyReviewsFilter.Negative))
            awaitState { it.filter == MyReviewsFilter.Negative }
            runCurrent()
            assertEquals(listOf(MyReviewsFilter.All, MyReviewsFilter.Negative), repository.requests.map { it.first })
            assertEquals(1, paging.size)
            assertEquals("2", paging.peek(0)?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun loadsFollowingPageAndRetriesListFailure() = runTest {
        val repository = ReviewsRepository().apply { failList = true }
        presenter(repository).test {
            awaitItem()
            runCurrent()
            assertTrue(paging.loadStateFlow.value?.refresh is LoadState.Error)
            repository.failList = false
            paging.retry()
            runCurrent()
            assertEquals(2, paging.size)
            paging[1]
            runCurrent()
            assertEquals(3, paging.size)
            assertTrue(repository.requests.any { it.second == 2 })
            assertEquals("3", paging.peek(2)?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun summaryFailureCanBeRetriedWithoutDiscardingReviews() = runTest {
        val repository = ReviewsRepository().apply { failSummary = true }
        presenter(repository).test {
            val failed = awaitState { it.summaryError }
            runCurrent()
            assertNull(failed.summary)
            assertEquals(2, paging.size)
            repository.failSummary = false
            failed.eventSink(MyReviewsEvent.RefreshSummary)
            val recovered = awaitState { it.summary?.total == 3L && !it.summaryError }
            assertEquals(2L, recovered.count(MyReviewsFilter.Positive))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun refreshesSuccessfulSummaryWithoutDiscardingPreviousData() = runTest {
        val repository = ReviewsRepository()
        presenter(repository).test {
            val loaded = awaitState { it.summary?.total == 3L }
            repository.reviews = repository.reviews.take(1)
            loaded.eventSink(MyReviewsEvent.RefreshSummary)
            val refreshing = awaitState { it.isLoadingSummary }
            assertEquals(3L, refreshing.summary?.total)
            val refreshed = awaitState { !it.isLoadingSummary && it.summary?.total == 1L }
            assertEquals(1L, refreshed.count(MyReviewsFilter.All))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun backNavigatesToProfile() = runTest {
        val navigator = FakeNavigator(ProfileScreen, MyReviewsScreen)
        presenter(ReviewsRepository(), navigator).test {
            val loaded = awaitState { it.summary != null }
            loaded.eventSink(MyReviewsEvent.Back)
            assertEquals(MyReviewsScreen, navigator.awaitPop().poppedScreen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun obsoleteFilterRequestIsCancelledBeforeNewFilterLoads() = runTest {
        val repository = ReviewsRepository().apply {
            blockedFilter = MyReviewsFilter.Positive
            listGate = CompletableDeferred()
        }
        presenter(repository).test {
            val loaded = awaitState { it.summary != null }
            loaded.eventSink(MyReviewsEvent.FilterSelected(MyReviewsFilter.Positive))
            val positive = awaitState { it.filter == MyReviewsFilter.Positive }
            runCurrent()
            positive.eventSink(MyReviewsEvent.FilterSelected(MyReviewsFilter.Negative))
            awaitState { it.filter == MyReviewsFilter.Negative }
            runCurrent()
            assertTrue(repository.listCancelled)
            assertEquals(1, paging.size)
            assertEquals("2", paging.peek(0)?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(
        repository: ReviewsRepository,
        navigator: FakeNavigator = FakeNavigator(MyReviewsScreen),
    ): Presenter<MyReviewsState> {
        val delegate = MyReviewsPresenter(
            navigator = navigator,
            repository = repository,
            myReviewsPager = MyReviewsPager(repository = repository),
        )
        paging = object : PagingDataPresenter<MyReview>(mainContext = Dispatchers.Main) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<MyReview>) = Unit
        }
        return object : Presenter<MyReviewsState> {
            @Composable
            override fun present(): MyReviewsState {
                val state = delegate.present()
                LaunchedEffect(state.items) { state.items.collectLatest(paging::collectFrom) }
                return state
            }
        }
    }

    private suspend fun CircuitReceiveTurbine<MyReviewsState>.awaitState(
        predicate: (MyReviewsState) -> Boolean,
    ): MyReviewsState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class ReviewsRepository : ProfileRepository {
    var reviews = listOf(firstReview, firstReview.copy(id = "2", rating = 1), firstReview.copy(id = "3", rating = 4))
    val requests = mutableListOf<Pair<MyReviewsFilter, Int>>()
    var failList = false
    var failSummary = false
    var blockedFilter: MyReviewsFilter? = null
    var listGate: CompletableDeferred<Unit>? = null
    var listCancelled = false

    override suspend fun getMyReviews(page: Int, perPage: Int, filter: MyReviewsFilter): Page<MyReview> {
        requests += filter to page
        if (filter == blockedFilter) {
            try {
                listGate?.await()
            } catch (exception: CancellationException) {
                listCancelled = true
                throw exception
            }
        }
        if (failList) throw ApiException("Reviews unavailable")
        val filtered = reviews.filter {
            when (filter) {
                MyReviewsFilter.All -> true
                MyReviewsFilter.Positive -> it.rating >= 4
                MyReviewsFilter.Neutral -> it.rating == 3
                MyReviewsFilter.Negative -> it.rating <= 2
            }
        }
        return Page(
            data = ImmutableList(filtered.drop((page - 1) * 2).take(2)),
            currentPage = page,
            perPage = 2,
            lastPage = if (filtered.size > 2) 2 else 1,
            total = filtered.size.toLong(),
        )
    }

    override suspend fun getMyReviewsSummary(): MyReviewsSummary {
        if (failSummary) throw ApiException("Summary unavailable")
        return MyReviewsSummary(
            total = reviews.size.toLong(),
            averageRating = if (reviews.isEmpty()) null else 3.3,
            positivePercentage = 66.7,
            counts = MyReviewCounts(
                all = reviews.size.toLong(),
                positive = reviews.count { it.rating >= 4 }.toLong(),
                neutral = reviews.count { it.rating == 3 }.toLong(),
                negative = reviews.count { it.rating <= 2 }.toLong(),
            ),
        )
    }

    override suspend fun deleteMyReview(reviewId: String) = error("Unused")
    override suspend fun updateMyReview(reviewId: String, rating: Int, comment: String?) = error("Unused")

    override fun observeStoredProfile() = error("Unused")
    override suspend fun getStoredProfile() = error("Unused")
    override suspend fun getProfile() = error("Unused")
    override suspend fun getListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getBids(page: Int, perPage: Int, filter: BidsFilter) = error("Unused")
    override suspend fun getSoldListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviews(sellerId: String, page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviewsSummary(sellerId: String) = error("Unused")
    override suspend fun createReview(orderId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun getReviewsForModeration(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun deleteReviewForModeration(reviewId: String) = error("Unused")
    override suspend fun getFollowers(page: Int, perPage: Int) = error("Unused")
    override suspend fun getFollowing(page: Int, perPage: Int) = error("Unused")
}

private val firstReview = MyReview(
    id = "1",
    rating = 5,
    comment = "Original",
    createdAt = "2026-11-24T10:00:00Z",
    updatedAt = "2026-11-24T10:00:00Z",
    reviewer = ReviewUser(id = "9", name = "Buyer", username = null, avatarUrl = null),
    orderId = "71",
    product = MyReviewProduct(id = "21", title = "Product 1", imageUrl = null),
    seller = ReviewUser(id = "10", name = "Seller", username = null, avatarUrl = null),
)
