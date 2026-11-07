package com.nesyou.popli.ui.profile.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.paging.LoadState
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.nesyou.popli.data.catalog.paging.MyOrdersPager
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.orders.models.Order
import com.nesyou.popli.domain.orders.models.OrderCounts
import com.nesyou.popli.domain.orders.models.OrdersFilter
import com.nesyou.popli.domain.orders.models.OrdersPage
import com.nesyou.popli.domain.orders.repositories.OrdersRepository
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.ui.navigation.MyOrdersScreen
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
class MyOrdersPresenterTest {
    private lateinit var paging: PagingDataPresenter<Order>

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsServerOrdersAndCountsAndSwitchesServerFilter() = runTest {
        val repository = FakeOrdersRepository()
        presenter(repository = repository).test {
            val state = awaitState { it.counts.all == 12L }
            runCurrent()
            assertEquals(2, paging.size)
            assertEquals(listOf(OrdersFilter.All), repository.filters)
            assertEquals(7L, state.counts.active)
            assertEquals(5L, state.counts.completed)
            state.eventSink(MyOrdersEvent.Filter(OrdersFilter.Completed))
            awaitState { it.filter == OrdersFilter.Completed }
            runCurrent()
            assertEquals(listOf(OrdersFilter.All, OrdersFilter.Completed), repository.filters)
            assertEquals(1, paging.size)
            assertEquals("completed", paging.peek(0)?.status)
            assertEquals(12L, state.counts.all)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun detailsSelectsRealOrderAndCanBeDismissed() = runTest {
        presenter(repository = FakeOrdersRepository()).test {
            val state = awaitItem()
            state.eventSink(MyOrdersEvent.Details(activeOrder))
            val selected = awaitState { it.selectedOrder != null }
            assertEquals(81L, selected.selectedOrder?.id)
            assertEquals("PO10482", selected.selectedOrder?.orderNumber)
            selected.eventSink(MyOrdersEvent.Details(null))
            awaitState { it.selectedOrder == null }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun exposesPagingFailureAndLoadsOrdersAfterRetry() = runTest {
        val repository = FakeOrdersRepository().apply { fail = true }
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

    @Test
    fun mapsServerFieldsWithoutInventingMissingDatesOrImages() {
        val summary = activeOrder.copy(createdAt = null).toSummary()
        assertEquals("PO10482", summary.id)
        assertEquals("EU 42 · Black / White", summary.variant)
        assertEquals("Seller", summary.seller)
        assertEquals(185000L, summary.totalMinor)
        assertEquals(OrderStatus.Shipped, summary.status)
        assertEquals(null, summary.imageUrl)
        assertEquals(null, summary.placedDate)
        assertEquals(null, summary.deliveryDate)
    }

    @Test
    fun emptyAttributesProduceNoVariantLabel() {
        val summary = activeOrder.copy(attributes = emptyMap()).toSummary()
        assertEquals("", summary.variant)
    }

    @Test
    fun distinguishesAllServerStatusesAndPreservesUnknownLabels() {
        for ((label, expected) in listOf(
            "Pending payment" to OrderStatus.PendingPayment,
            "Processing" to OrderStatus.Processing,
            "Shipped" to OrderStatus.Shipped,
            "Delivered" to OrderStatus.Delivered,
            "Cancelled" to OrderStatus.Cancelled,
            "Awaiting pickup" to OrderStatus.Unknown,
        )) {
            val summary = activeOrder.copy(statusLabel = label).toSummary()
            assertEquals(expected, summary.status)
            assertEquals(label, summary.statusLabel)
        }
    }

    @Test
    fun usesActualDeliveryDateForCompletedOrdersAndEstimateForActiveOrders() {
        val estimate = com.nesyou.popli.domain.orders.models.DeliveryEstimate(
            from = "2026-11-09",
            to = "2026-11-11",
        )
        val shipped = activeOrder.copy(estimatedDelivery = estimate).toSummary()
        assertEquals("2026-11-09 – 2026-11-11", shipped.deliveryDate)
        assertEquals("2026-11-05", shipped.placedDate)
        val delivered = completedOrder.copy(
            estimatedDelivery = estimate,
            deliveredAt = "2026-11-07T12:00:00Z",
        ).toSummary()
        assertEquals("2026-11-07", delivered.deliveryDate)
        val cancelled = activeOrder.copy(statusLabel = "Cancelled", estimatedDelivery = estimate).toSummary()
        assertEquals(null, cancelled.deliveryDate)
    }

    private fun presenter(
        repository: FakeOrdersRepository,
        navigator: FakeNavigator = FakeNavigator(MyOrdersScreen),
    ): Presenter<MyOrdersState> {
        val presenter = MyOrdersPresenter(
            navigator = navigator,
            myOrdersPager = MyOrdersPager(repository = repository),
        )
        paging = object : PagingDataPresenter<Order>(mainContext = Dispatchers.Main) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Order>) = Unit
        }
        return object : Presenter<MyOrdersState> {
            @Composable
            override fun present(): MyOrdersState {
                val state = presenter.present()
                LaunchedEffect(state.orders) {
                    state.orders.collectLatest(paging::collectFrom)
                }
                return state
            }
        }
    }

    private suspend fun CircuitReceiveTurbine<MyOrdersState>.awaitState(
        predicate: (MyOrdersState) -> Boolean,
    ): MyOrdersState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FakeOrdersRepository : OrdersRepository {
    val filters = mutableListOf<OrdersFilter>()
    var fail = false

    override suspend fun getOrders(page: Int, perPage: Int, filter: OrdersFilter): OrdersPage {
        filters += filter
        if (fail) error("Orders unavailable")
        val orders = when (filter) {
            OrdersFilter.All -> listOf(activeOrder, completedOrder)
            OrdersFilter.Active -> listOf(activeOrder)
            OrdersFilter.Completed -> listOf(completedOrder)
        }
        return OrdersPage(
            page = Page(
                data = ImmutableList(orders),
                currentPage = page,
                lastPage = page,
                perPage = perPage,
                total = if (filter == OrdersFilter.All) 12 else 5,
            ),
            counts = OrderCounts(all = 12, active = 7, completed = 5),
        )
    }

}

private val activeOrder = Order(
    id = 81,
    orderNumber = "PO10482",
    auctionId = 51,
    title = "Shoes",
    imageUrl = null,
    attributes = mapOf("size" to "EU 42", "colorway" to "Black / White"),
    quantity = 1,
    amountMinor = 185000,
    currency = "MAD",
    status = "shipped",
    statusLabel = "Shipped",
    estimatedDelivery = null,
    deliveredAt = null,
    buyer = PublicUser(id = 7),
    seller = PublicUser(id = 9, name = "Seller"),
    hasReview = false,
    createdAt = "2026-11-05T12:00:00Z",
    paidAt = null,
    shippedAt = null,
    completedAt = null,
)
private val completedOrder = activeOrder.copy(id = 82, status = "completed", statusLabel = "Delivered")
