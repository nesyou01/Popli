package com.nesyou.popli.ui.home.cart

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.nesyou.popli.data.catalog.paging.CartItemsPager
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.domain.cart.models.CartAvailability
import com.nesyou.popli.domain.cart.models.CartItem
import com.nesyou.popli.domain.cart.repositories.CartRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.ui.navigation.CartScreen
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
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CartPresenterTest {
    private lateinit var paging: PagingDataPresenter<CartItem>

    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun readsStoredItemsAndPersistsQuantityChangesWithoutSync() = runTest {
        val repository = FakeCartRepository()
        presenter(repository).test {
            val initial = awaitItem()
            runCurrent()
            assertEquals(1, paging.size)
            assertEquals(78001L, paging.peek(0)?.unitPriceMinor)
            initial.eventSink(CartEvent.Increase(requireNotNull(paging.peek(0))))
            val increased = awaitState { it.items !== initial.items && it.updating.isEmpty() }
            runCurrent()
            assertEquals(2, paging.peek(0)?.quantity)
            increased.eventSink(CartEvent.Decrease(requireNotNull(paging.peek(0))))
            val decreased = awaitState { it.items !== increased.items && it.updating.isEmpty() }
            runCurrent()
            assertEquals(1, paging.peek(0)?.quantity)
            decreased.eventSink(CartEvent.Decrease(requireNotNull(paging.peek(0))))
            runCurrent()
            assertEquals(listOf(2, 1), repository.quantities)
            assertEquals(0, repository.syncCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun removalRefreshesPagingAndEmptyCartHasNoSampleItems() = runTest {
        val repository = FakeCartRepository()
        presenter(repository).test {
            val initial = awaitItem()
            runCurrent()
            initial.eventSink(CartEvent.Remove(requireNotNull(paging.peek(0))))
            awaitState { it.items !== initial.items && it.updating.isEmpty() }
            runCurrent()
            assertEquals(listOf(41L), repository.removed)
            assertEquals(0, paging.size)
            cancelAndIgnoreRemainingEvents()
        }
        presenter(repository).test {
            awaitItem()
            runCurrent()
            assertEquals(0, paging.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun duplicateEditsAreBlockedAndFailureKeepsStoredItems() = runTest {
        val repository = FakeCartRepository().apply { gate = CompletableDeferred(); fail = true }
        presenter(repository).test {
            val initial = awaitItem()
            runCurrent()
            val item = requireNotNull(paging.peek(0))
            initial.eventSink(CartEvent.Increase(item))
            initial.eventSink(CartEvent.Increase(item))
            runCurrent()
            assertEquals(listOf(2), repository.quantities)
            repository.gate!!.complete(Unit)
            val failed = awaitState { it.error != null && it.updating.isEmpty() }
            assertEquals("Cannot update", failed.error)
            assertEquals(1, paging.peek(0)?.quantity)
            repository.fail = false
            failed.eventSink(CartEvent.Increase(item))
            awaitState { it.items !== initial.items && it.updating.isEmpty() }
            runCurrent()
            assertEquals(2, paging.peek(0)?.quantity)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun increaseStopsAtAvailableStock() = runTest {
        val repository = FakeCartRepository().apply { items = listOf(cartItem.copy(availableStock = 1)) }
        presenter(repository).test {
            val initial = awaitItem()
            runCurrent()
            initial.eventSink(CartEvent.Increase(requireNotNull(paging.peek(0))))
            runCurrent()
            assertTrue(repository.quantities.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(repository: FakeCartRepository): Presenter<CartState> {
        val presenter = CartPresenter(
            navigator = FakeNavigator(CartScreen),
            cartItemsPager = CartItemsPager(repository),
            repository = repository,
        )
        paging = object : PagingDataPresenter<CartItem>(mainContext = Dispatchers.Main) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<CartItem>) = Unit
        }
        return object : Presenter<CartState> {
            @Composable override fun present(): CartState {
                val state = presenter.present()
                LaunchedEffect(state.items) { state.items.collectLatest(paging::collectFrom) }
                return state
            }
        }
    }

    private suspend fun CircuitReceiveTurbine<CartState>.awaitState(predicate: (CartState) -> Boolean): CartState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FakeCartRepository : CartRepository {
    var items = listOf(cartItem)
    val quantities = mutableListOf<Int>()
    val removed = mutableListOf<Long>()
    var syncCalls = 0
    var gate: CompletableDeferred<Unit>? = null
    var fail = false

    override suspend fun getCartItems(page: Int, perPage: Int): Page<CartItem> = Page(
        data = ImmutableList(items.drop((page - 1) * perPage).take(perPage)),
        currentPage = page,
        perPage = perPage,
        hasNextPage = page * perPage < items.size,
    )
    override suspend fun upsertItem(item: CartItem) { items = items.filterNot { it.variantId == item.variantId } + item }
    override suspend fun setQuantity(variantId: Long, quantity: Int) {
        quantities += quantity
        gate?.await()
        if (fail) throw ApiException("Cannot update")
        items = items.map { if (it.variantId == variantId) it.copy(quantity = quantity, lineTotalMinor = it.unitPriceMinor * quantity) else it }
    }
    override suspend fun removeItem(variantId: Long) {
        removed += variantId
        items = items.filterNot { it.variantId == variantId }
    }
    override suspend fun clearCart() { items = emptyList() }
    override suspend fun syncCart() { syncCalls++ }
}

private val cartItem = CartItem(
    variantId = 41, offerId = 31, productId = 21, title = "Stored sneakers", imageUrl = null,
    variantName = "Size 42", variantAttributes = mapOf("size" to "42"), quantity = 1,
    unitPriceMinor = 78001, lineTotalMinor = 78001, currency = "MAD", availableStock = 3,
    availability = CartAvailability.Available,
)
