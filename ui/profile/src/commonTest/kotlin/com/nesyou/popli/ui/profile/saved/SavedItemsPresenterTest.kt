package com.nesyou.popli.ui.profile.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.nesyou.popli.data.catalog.paging.FavoritesPager
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.domain.favorites.models.FavoriteCounts
import com.nesyou.popli.domain.favorites.models.FavoriteType
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.models.FavoritesPage
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SavedItemsPresenterTest {
    private lateinit var paging: PagingDataPresenter<Favorite>
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsServerCountsAndSwitchesServerFilter() = runTest {
        val repository = FakeFavoritesRepository()
        presenter(repository).test {
            val state = awaitState { it.counts.all == 2L }
            runCurrent()
            assertEquals(2, paging.size)
            assertEquals(listOf(FavoritesFilter.All), repository.filters)
            state.eventSink(SavedItemsEvent.Filter(FavoritesFilter.Products))
            val filtered = awaitState { it.filter == FavoritesFilter.Products }
            runCurrent()
            assertEquals(listOf(FavoritesFilter.All, FavoritesFilter.Products), repository.filters)
            assertEquals(1, paging.size)
            assertEquals(2L, filtered.counts.all)
            assertEquals(FavoriteType.Product, paging.peek(0)?.type)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun removesProductByProductIdAndRefreshesCounts() = runTest {
        val repository = FakeFavoritesRepository()
        presenter(repository).test {
            val state = awaitState { it.counts.all == 2L }
            state.eventSink(SavedItemsEvent.Remove(product))
            val refreshed = awaitState { it.counts.all == 1L }
            runCurrent()
            assertEquals(listOf("product:22"), repository.removed)
            assertEquals(1, paging.size)
            assertEquals(FavoriteType.Auction, paging.peek(0)?.type)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun guardsDuplicateRemovalAndKeepsOverlappingAuctionAndProductIdsDistinct() = runTest {
        val repository = FakeFavoritesRepository().apply { gate = CompletableDeferred() }
        presenter(repository).test {
            val state = awaitState { it.counts.all == 2L }
            state.eventSink(SavedItemsEvent.Remove(auction))
            state.eventSink(SavedItemsEvent.Remove(auction))
            runCurrent()
            assertEquals(listOf("auction:51"), repository.removed)
            repository.gate!!.complete(Unit)
            val refreshed = awaitState { it.counts.all == 1L }
            runCurrent()
            assertEquals(FavoriteType.Product, paging.peek(0)?.type)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun failedRemovalKeepsSavedItemsAndAllowsRetry() = runTest {
        val repository = FakeFavoritesRepository().apply { failRemoval = true }
        presenter(repository).test {
            val state = awaitState { it.counts.all == 2L }
            state.eventSink(SavedItemsEvent.Remove(product))
            val failed = awaitState { it.error != null && it.removing.isEmpty() }
            assertNotNull(failed.error)
            assertEquals(2, paging.size)
            assertEquals(2L, failed.counts.all)
            repository.failRemoval = false
            failed.eventSink(SavedItemsEvent.Remove(product))
            awaitState { it.counts.all == 1L }
            assertEquals(listOf("product:22", "product:22"), repository.removed)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun auctionActionNavigatesToRealAuction() = runTest {
        val navigator = FakeNavigator(SavedItemsScreen)
        presenter(repository = FakeFavoritesRepository(), navigator = navigator).test {
            val state = awaitItem()
            state.eventSink(SavedItemsEvent.Action(auction))
            assertEquals(AuctionDetailsScreen(auctionId = 51.toString()), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(
        repository: FakeFavoritesRepository,
        navigator: FakeNavigator = FakeNavigator(SavedItemsScreen),
    ): Presenter<SavedItemsState> {
        val presenter = SavedItemsPresenter(
            navigator = navigator,
            favoritesPager = FavoritesPager(repository = repository),
            repository = repository,
        )
        paging = object : PagingDataPresenter<Favorite>(mainContext = Dispatchers.Main) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Favorite>) = Unit
        }
        return object : Presenter<SavedItemsState> {
            @Composable
            override fun present(): SavedItemsState {
                val state = presenter.present()
                LaunchedEffect(state.items) {
                    state.items.collectLatest(paging::collectFrom)
                }
                return state
            }
        }
    }

    private suspend fun CircuitReceiveTurbine<SavedItemsState>.awaitState(
        predicate: (SavedItemsState) -> Boolean,
    ): SavedItemsState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FakeFavoritesRepository : FavoritesRepository {
    val filters = mutableListOf<FavoritesFilter>()
    val removed = mutableListOf<String>()
    var gate: CompletableDeferred<Unit>? = null
    var failRemoval = false
    private var favorites = listOf(auction, product)

    override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage {
        assertEquals(1, page)
        assertEquals(20, perPage)
        filters += filter
        val filtered = favorites.filter {
            filter == FavoritesFilter.All ||
                (filter == FavoritesFilter.Auctions && it.type == FavoriteType.Auction) ||
                (filter == FavoritesFilter.Products && it.type == FavoriteType.Product)
        }
        return FavoritesPage(
            page = Page(data = ImmutableList(filtered), currentPage = 1, lastPage = 1, perPage = 20, total = filtered.size.toLong()),
            counts = FavoriteCounts(
                all = favorites.size.toLong(),
                auctions = favorites.count { it.type == FavoriteType.Auction }.toLong(),
                products = favorites.count { it.type == FavoriteType.Product }.toLong(),
            ),
        )
    }

    override suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean) {
        assertTrue(!isFavorite)
        removed += "auction:$auctionId"
        remove(FavoriteType.Auction)
    }

    override suspend fun setProductFavorite(productId: String, isFavorite: Boolean) {
        assertTrue(!isFavorite)
        removed += "product:$productId"
        remove(FavoriteType.Product)
    }

    private suspend fun remove(type: FavoriteType) {
        gate?.await()
        if (failRemoval) throw ApiException(message = "Removal failed")
        favorites = favorites.filterNot { it.type == type }
    }
}

private val auction = Favorite(
    id = 51, type = FavoriteType.Auction, productId = 21, sellingMethod = SellingMethod.Auction,
    savedAt = null, title = "Shoes", imageUrl = null, condition = ProductCondition.New,
    conditionLabel = "New", attributes = emptyMap(), isFavorited = true, priceMinor = 50000,
    currency = "MAD", canView = true, isEndingSoon = false, auction = null, offer = null,
    seller = PublicUser(id = 1, name = "Seller", username = null, avatarUrl = null),
)
private val product = auction.copy(id = 51, productId = 22, type = FavoriteType.Product, sellingMethod = SellingMethod.FixedPrice)
