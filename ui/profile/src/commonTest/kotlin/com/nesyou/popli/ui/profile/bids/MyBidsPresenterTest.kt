package com.nesyou.popli.ui.profile.bids

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.paging.LoadState
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.nesyou.popli.data.user.paging.MyBidsPager
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidCounts
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.BidsPage
import com.nesyou.popli.domain.user.models.MyBid
import com.nesyou.popli.domain.user.models.UserSummary
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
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
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MyBidsPresenterTest {
    private lateinit var paging: PagingDataPresenter<MyBid>

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsServerBidsAndCountsAndSwitchesServerFilter() = runTest {
        val repository = FakeBidsRepository()
        presenter(repository = repository).test {
            val state = awaitState { it.counts.all == 12L }
            runCurrent()
            assertEquals(2, paging.size)
            assertEquals(listOf(BidsFilter.All), repository.filters)
            assertEquals(7L, state.counts.active)
            assertEquals(5L, state.counts.ended)
            state.eventSink(MyBidsEvent.Filter(BidsFilter.Ended))
            awaitState { it.filter == BidsFilter.Ended }
            runCurrent()
            assertEquals(listOf(BidsFilter.All, BidsFilter.Ended), repository.filters)
            assertEquals(1, paging.size)
            assertEquals("won", paging.peek(0)?.bidStatus)
            assertEquals(12L, state.counts.all)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun auctionActionNavigatesUsingAuctionIdRatherThanProductId() = runTest {
        val navigator = FakeNavigator(MyBidsScreen)
        presenter(repository = FakeBidsRepository(), navigator = navigator).test {
            val state = awaitItem()
            state.eventSink(MyBidsEvent.Action(activeBid))
            assertEquals(AuctionDetailsScreen(auctionId = "01AUCTION"), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun exposesPagingFailureAndLoadsBidsAfterRetry() = runTest {
        val repository = FakeBidsRepository().apply { fail = true }
        presenter(repository = repository).test {
            awaitItem()
            runCurrent()
            assertTrue(paging.loadStateFlow.value?.refresh is LoadState.Error)
            assertEquals(0, paging.size)
            repository.fail = false
            paging.retry()
            awaitState { it.counts.all == 12L }
            runCurrent()
            assertEquals(2, paging.size)
            assertTrue(paging.loadStateFlow.value?.refresh is LoadState.NotLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(
        repository: FakeBidsRepository,
        navigator: FakeNavigator = FakeNavigator(MyBidsScreen),
    ): Presenter<MyBidsState> {
        val presenter = MyBidsPresenter(
            navigator = navigator,
            myBidsPager = MyBidsPager(repository = repository),
        )
        paging = object : PagingDataPresenter<MyBid>(mainContext = Dispatchers.Main) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<MyBid>) = Unit
        }
        return object : Presenter<MyBidsState> {
            @Composable
            override fun present(): MyBidsState {
                val state = presenter.present()
                LaunchedEffect(state.items) {
                    state.items.collectLatest(paging::collectFrom)
                }
                return state
            }
        }
    }

    private suspend fun CircuitReceiveTurbine<MyBidsState>.awaitState(
        predicate: (MyBidsState) -> Boolean,
    ): MyBidsState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FakeBidsRepository : ProfileRepository {
    val filters = mutableListOf<BidsFilter>()
    var fail = false

    override suspend fun getBids(page: Int, perPage: Int, filter: BidsFilter): BidsPage {
        filters += filter
        if (fail) error("Bids unavailable")
        val bids = when (filter) {
            BidsFilter.All -> listOf(activeBid, endedBid)
            BidsFilter.Active -> listOf(activeBid)
            BidsFilter.Ended -> listOf(endedBid)
        }
        return BidsPage(
            page = Page(
                data = ImmutableList(bids),
                currentPage = page,
                lastPage = page,
                perPage = perPage,
                total = if (filter == BidsFilter.All) 12 else 5,
            ),
            counts = BidCounts(all = 12, active = 7, ended = 5),
        )
    }

    override fun observeStoredProfile() = error("Unused")
    override suspend fun getStoredProfile() = error("Unused")
    override suspend fun getProfile() = error("Unused")
    override suspend fun getListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getSoldListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviews(sellerId: String, page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviewsSummary(sellerId: String) = error("Unused")
    override suspend fun createReview(orderId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun getReviewsForModeration(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun deleteReviewForModeration(reviewId: String) = error("Unused")
    override suspend fun getMyReviews(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun getMyReviewsSummary() = error("Unused")
    override suspend fun updateMyReview(reviewId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun deleteMyReview(reviewId: String) = error("Unused")
    override suspend fun getFollowers(page: Int, perPage: Int) = error("Unused")
    override suspend fun getFollowing(page: Int, perPage: Int) = error("Unused")
}

private val activeBid = MyBid(
    auctionId = "01AUCTION",
    productId = "01PRODUCT",
    title = "Shoes",
    imageUrl = null,
    currentBidMinor = 50000,
    currency = "MAD",
    auctionStatus = "active",
    startsAt = "2026-11-01T12:00:00Z",
    endsAt = "2026-11-08T12:00:00Z",
    bidCount = 3,
    isFavorited = false,
    myBidMinor = 45000,
    bidStatus = "outbid",
    seller = UserSummary(id = "01SELLER", name = null, username = null, avatarUrl = null),
)
private val endedBid = activeBid.copy(auctionId = "01ENDED", auctionStatus = "sold", bidStatus = "won")
