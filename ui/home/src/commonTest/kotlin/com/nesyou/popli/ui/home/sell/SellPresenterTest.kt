package com.nesyou.popli.ui.home.sell

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.withCompositionLocals
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.home.paging.CategoryPager
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.CategoryAttribute
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.domain.sell.repositories.SellRepository
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.LocalLoadingManager
import com.nesyou.popli.ui.core.utils.currentTimeMillis
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.overlays.SellCategoryResult
import com.nesyou.popli.ui.home.overlays.SellConditionResult
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.overlay.LocalOverlayHost
import com.slack.circuit.overlay.OverlayHost
import com.slack.circuit.overlay.ReadOnlyOverlayApi
import com.slack.circuit.overlay.rememberOverlayHost
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SellPresenterTest {
    private lateinit var overlayHost: OverlayHost

    @Test
    fun openingSellPrefetchesOnlyFirstCategoryPage() = runTest {
        val home = PresenterHomeRepositoryFake()
        presenter(home = home).test {
            awaitItem()
            runCurrent()
            assertEquals(0, home.allCategoryCalls)
            assertEquals(listOf(1), home.requestedPages)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun editingInvalidTextClearsOnlyThatErrorUntilContinue() = runTest {
        presenter().test {
            val state = awaitItem()
            state.eventSink(SellEvent.Continue)
            runCurrent()
            assertNotNull(state.validation.result(field = SellInput.Title)?.errorMsgId)
            state.textFields.title.setTextAndPlaceCursorAtEnd(" ")
            runCurrent()
            assertNull(state.validation.result(field = SellInput.Title))
            assertNotNull(state.validation.result(field = SellInput.Description)?.errorMsgId)
            state.eventSink(SellEvent.Continue)
            runCurrent()
            assertNotNull(state.validation.result(field = SellInput.Title)?.errorMsgId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun invalidContinueRevealsErrorsAndDoesNotPublish() = runTest {
        var calls = 0
        presenter(sell = PresenterSellRepositoryFake { calls++; receipt() }).test {
            val loaded = awaitItem()
            loaded.eventSink(SellEvent.Continue)
            runCurrent()
            assertEquals(1, loaded.step)
            assertNotNull(loaded.validation.result(field = SellInput.Title)?.errorMsgId)
            assertNotNull(loaded.validation.result(field = SellInput.Description)?.errorMsgId)
            assertEquals(0, calls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun invalidReviewReturnsToTheInputStepAndDoesNotPublish() = runTest {
        var calls = 0
        presenter(sell = PresenterSellRepositoryFake { calls++; receipt() }).test {
            val review = prepareReview()
            review.textFields.price.setTextAndPlaceCursorAtEnd("0")
            review.eventSink(SellEvent.Continue)
            val pricing = awaitState { it.step == 4 }
            assertNotNull(pricing.validation.result(field = SellInput.Price)?.errorMsgId)
            assertEquals(0, calls)
            pricing.textFields.price.setTextAndPlaceCursorAtEnd("25")
            runCurrent()
            assertNull(pricing.validation.result(field = SellInput.Price))
            pricing.eventSink(SellEvent.Continue)
            awaitState { it.step == 5 }.eventSink(SellEvent.Continue)
            awaitState { it.step == 6 }
            assertEquals(1, calls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun textEditsAreValidatedAndSubmittedOnContinue() = runTest {
        var submitted: CreateListing? = null
        presenter(sell = PresenterSellRepositoryFake { submitted = it; receipt() }).test {
            val review = prepareReview()
            review.textFields.title.setTextAndPlaceCursorAtEnd(" ")
            assertTrue(review.canContinue)
            review.textFields.title.setTextAndPlaceCursorAtEnd(" Updated shoes ")
            review.textFields.price.setTextAndPlaceCursorAtEnd("42.50")
            review.textFields.attributes.getValue("size").setTextAndPlaceCursorAtEnd("40")
            assertTrue(review.canContinue)
            review.eventSink(SellEvent.Continue)
            val published = awaitState { it.step == 6 && !it.isPublishing }
            assertTrue(review.textFields.title === published.textFields.title)
            val listing = assertNotNull(submitted)
            assertEquals("Updated shoes", listing.title)
            assertEquals(mapOf("size" to "40"), listing.attributes)
            assertEquals(4250L, (listing.pricing as com.nesyou.popli.domain.sell.models.ListingPricing.Auction).startingPriceMinor)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun publishingUsesSharedLoadingAndReportsErrorsInSnackbar() = runTest {
        val response = CompletableDeferred<CreatedListing>()
        val loadingManager = LoadingManager()
        val snackbarHostState = SnackbarHostState()
        presenter(
            sell = PresenterSellRepositoryFake { response.await() },
            loadingManager = loadingManager,
            snackbarHostState = snackbarHostState,
        ).test {
            prepareReview().eventSink(SellEvent.Continue)
            awaitState { it.isPublishing }
            runCurrent()
            assertTrue(loadingManager.isLoading)
            response.completeExceptionally(ApiException("Invalid listing"))
            awaitState { it.error == SellError.Publish && !it.isPublishing }
            runCurrent()
            assertFalse(loadingManager.isLoading)
            assertEquals("Invalid listing", snackbarHostState.currentSnackbarData?.visuals?.message)
            snackbarHostState.currentSnackbarData?.dismiss()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun leavingPresenterCancelsPublishingAndClearsSharedLoading() = runTest {
        val response = CompletableDeferred<CreatedListing>()
        val loadingManager = LoadingManager()
        var requestFinished = false
        presenter(
            sell = PresenterSellRepositoryFake {
                try {
                    response.await()
                } finally {
                    requestFinished = true
                }
            },
            loadingManager = loadingManager,
        ).test {
            prepareReview().eventSink(SellEvent.Continue)
            awaitState { it.isPublishing }
            runCurrent()
            assertTrue(loadingManager.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
        runCurrent()
        assertTrue(requestFinished)
        assertFalse(loadingManager.isLoading)
    }

    @Test
    fun successWaitsForResponseAndDuplicateSubmitIsIgnored() = runTest {
        val response = CompletableDeferred<CreatedListing>()
        var calls = 0
        presenter(sell = PresenterSellRepositoryFake { calls++; response.await() }).test {
            val review = prepareReview()
            review.eventSink(SellEvent.Continue)
            review.eventSink(SellEvent.Continue)
            val publishing = awaitState { it.isPublishing }
            publishing.eventSink(SellEvent.Back)
            runCurrent()
            assertEquals(1, calls)
            response.complete(receipt())
            val published = awaitState { it.step == 6 && !it.isPublishing }
            assertEquals("Shoes", published.textFields.title.text.toString())
            assertEquals(1L, published.createdListing?.id)
            published.eventSink(SellEvent.Continue)
            runCurrent()
            assertEquals(1, calls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun failureKeepsDraftAndAllowsExplicitRetry() = runTest {
        var calls = 0
        presenter(sell = PresenterSellRepositoryFake {
            if (++calls == 1) throw ApiException("Offline")
            receipt()
        }).test {
            prepareReview().eventSink(SellEvent.Continue)
            val failed = awaitState { it.error == SellError.Publish && !it.isPublishing }
            assertEquals(5, failed.step)
            assertEquals("Shoes", failed.textFields.title.text.toString())
            assertEquals(1, failed.photos.size)
            failed.eventSink(SellEvent.Continue)
            assertNotNull(awaitState { it.step == 6 && !it.isPublishing }.createdListing)
            assertEquals(2, calls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun cancelledRequestClearsBusyWithoutErrorAndAllowsRetry() = runTest {
        val firstResponse = CompletableDeferred<CreatedListing>()
        var calls = 0
        presenter(sell = PresenterSellRepositoryFake {
            if (++calls == 1) firstResponse.await() else receipt()
        }).test {
            prepareReview().eventSink(SellEvent.Continue)
            awaitState { it.isPublishing }
            firstResponse.cancel()
            val cancelled = awaitState { !it.isPublishing }
            assertNull(cancelled.error)
            assertEquals(5, cancelled.step)
            cancelled.eventSink(SellEvent.Continue)
            assertNotNull(awaitState { it.step == 6 && !it.isPublishing }.createdListing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun categorySelectionPreservesDraftEdits() = runTest {
        presenter().test {
            val initial = awaitItem()
            initial.textFields.title.setTextAndPlaceCursorAtEnd("My draft")
            selectCategory(state = initial, id = 9)
            val selected = awaitState { it.categoryId == testCategory(9).id }
            assertEquals("My draft", selected.textFields.title.text.toString())
            assertTrue(initial.textFields === selected.textFields)
            assertEquals("Shoes", selected.category)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun changingCategoryClearsAttributes() = runTest {
        presenter().test {
            val initial = awaitItem()
            selectCategory(state = initial, id = 9)
            val selected = awaitState { it.categoryId == testCategory(9).id }
            selected.textFields.attributes.getValue("size").setTextAndPlaceCursorAtEnd("40")
            selectCategory(state = selected, id = 10)
            assertTrue(awaitState { it.categoryId == testCategory(10).id }.textFields.attributes.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun invalidMediaAndReadFailurePreservePhotosAndValidSelectionIsCapped() = runTest {
        presenter().test {
            val loaded = awaitItem()
            val photo = ListingMedia("photo.jpg", "image/jpeg", byteArrayOf(1))
            loaded.eventSink(SellEvent.PhotosSelected(listOf(photo)))
            val selected = awaitState { it.photos.size == 1 }
            selected.eventSink(SellEvent.PhotosSelected(listOf(photo.copy(contentType = "image/gif"))))
            assertEquals(selected.photos, awaitState { it.error == SellError.Media }.photos)
            selected.eventSink(SellEvent.MediaLoadingChanged(true))
            val reading = awaitState { it.isReadingMedia }
            reading.eventSink(SellEvent.MediaFailed)
            reading.eventSink(SellEvent.MediaLoadingChanged(false))
            val failed = awaitState { !it.isReadingMedia }
            assertEquals(SellError.Media, failed.error)
            assertEquals(selected.photos, failed.photos)
            failed.eventSink(SellEvent.PhotosSelected(emptyList()))
            assertEquals(selected.photos, awaitState { it.error == null }.photos)
            failed.eventSink(SellEvent.PhotosSelected(List(15) { photo.copy(fileName = "photo$it.jpg") }))
            assertEquals(10, awaitState { it.photos.size == 10 }.photos.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun backMovesThroughStepsAndDonePopsTheScreen() = runTest {
        val navigator = FakeNavigator(SellScreen)
        presenter(navigator = navigator).test {
            val review = prepareReview()
            review.eventSink(SellEvent.Back)
            assertEquals(4, awaitState { it.step == 4 }.step)
            review.eventSink(SellEvent.Done)
            navigator.awaitPop()
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(
        home: HomeRepository = PresenterHomeRepositoryFake(),
        sell: SellRepository = PresenterSellRepositoryFake { receipt() },
        navigator: FakeNavigator = FakeNavigator(SellScreen),
        loadingManager: LoadingManager = LoadingManager(),
        snackbarHostState: SnackbarHostState = SnackbarHostState(),
    ): Presenter<SellState> {
        val presenter = SellPresenter(navigator = navigator, categoryPager = CategoryPager(repository = home), sellRepository = sell)
        return object : Presenter<SellState> {
            @Composable
            override fun present(): SellState = withCompositionLocals(
                LocalOverlayHost provides rememberOverlayHost().also { overlayHost = it },
                LocalLoadingManager provides loadingManager,
                LocalSnackbarHostState provides snackbarHostState,
            ) {
                presenter.present()
            }
        }
    }

    @OptIn(ReadOnlyOverlayApi::class)
    private suspend fun selectCategory(state: SellState, id: Long) {
        state.eventSink(SellEvent.ShowCategories)
        kotlinx.coroutines.yield()
        overlayHost.currentOverlayData!!.finish(SellCategoryResult(category = testCategory(id)))
        kotlinx.coroutines.yield()
    }

    @OptIn(ReadOnlyOverlayApi::class)
    private suspend fun selectCondition(state: SellState) {
        state.eventSink(SellEvent.ShowConditions)
        kotlinx.coroutines.yield()
        overlayHost.currentOverlayData!!.finish(
            SellConditionResult(condition = com.nesyou.popli.domain.catalog.models.ProductCondition.LikeNew)
        )
        kotlinx.coroutines.yield()
    }

    private suspend fun CircuitReceiveTurbine<SellState>.prepareReview(): SellState {
        val loaded = awaitItem()
        val now = currentTimeMillis()
        loaded.textFields.title.setTextAndPlaceCursorAtEnd("Shoes")
        loaded.textFields.description.setTextAndPlaceCursorAtEnd("Original box")
        loaded.textFields.price.setTextAndPlaceCursorAtEnd("123.45")
        loaded.textFields.increment.setTextAndPlaceCursorAtEnd("1")
        loaded.textFields.weight.setTextAndPlaceCursorAtEnd("1.2")
        loaded.textFields.dimensions.setTextAndPlaceCursorAtEnd("32 × 22 × 12")
        selectCategory(state = loaded, id = 9)
        selectCondition(state = loaded)
        val events = listOf(
            SellEvent.PhotosSelected(listOf(ListingMedia("photo.jpg", "image/jpeg", byteArrayOf(1)))),
            SellEvent.StartChanged(now + 3600000), SellEvent.EndChanged(now + 7200000),
        )
        events.forEach(loaded.eventSink)
        loaded.eventSink(SellEvent.SellingMethodChanged(SellingMethod.Auction))
        repeat(4) { loaded.eventSink(SellEvent.Continue) }
        return awaitState { it.step == 5 }
    }

    private suspend fun CircuitReceiveTurbine<SellState>.awaitState(predicate: (SellState) -> Boolean): SellState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private fun receipt() = CreatedListing(1, 2, SellingMethod.Auction, "scheduled")

private class PresenterSellRepositoryFake(val create: suspend (CreateListing) -> CreatedListing) : SellRepository {
    override suspend fun createListing(listing: CreateListing) = create(listing)
}

internal class PresenterHomeRepositoryFake : HomeRepository {
    var allCategoryCalls = 0
    val requestedPages = mutableListOf<Int>()
    var failedPage: Int? = null
    override suspend fun getCategories(): ImmutableList<Category> {
        allCategoryCalls++
        return ImmutableList(testCategory(9), testCategory(10))
    }
    override suspend fun getCategories(page: Int, perPage: Int): Page<Category> {
        requestedPages += page
        if (page == failedPage) error("Offline")
        return Page(
            data = ImmutableList((1L..10L).map(::testCategory).drop((page - 1) * perPage).take(perPage)),
            currentPage = page,
            lastPage = (10 + perPage - 1) / perPage,
            perPage = perPage,
            total = 10,
        )
    }
    override suspend fun getHomeFeed(page: Int, perPage: Int): Page<com.nesyou.popli.domain.home.models.HomeFeedItem> = error("unused")
    override suspend fun getHome(categoryId: String?): Home = error("unused")
    override suspend fun getAuctions(feed: AuctionFeed, categoryId: String?, filters: AuctionFilters, page: Int, perPage: Int): Page<Auction> = error("unused")
}

internal fun testCategory(id: Long): Category = Category(
    id = "01ARZ3NDEKTSV4RRFFQ69G5F${id.toString().padStart(2, 'A')}",
    name = if (id == 9L) "Shoes" else "Category $id",
    slug = "category-$id",
    iconUrl = "",
    attributes = if (id == 9L) listOf(CategoryAttribute("size", "Size", "text", emptyList(), false)) else emptyList(),
)
