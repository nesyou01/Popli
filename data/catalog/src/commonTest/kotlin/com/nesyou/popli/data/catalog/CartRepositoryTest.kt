package com.nesyou.popli.data.catalog

import androidx.paging.testing.asSnapshot
import com.nesyou.popli.data.catalog.constants.CartConstants.MAX_CART_ITEMS
import com.nesyou.popli.data.catalog.local.daos.CartDao
import com.nesyou.popli.data.catalog.local.entities.CartItemEntity
import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.mappers.toEntity
import com.nesyou.popli.data.catalog.paging.CartItemsPager
import com.nesyou.popli.data.catalog.repositories.CartRepositoryImpl
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.domain.cart.models.CartAvailability
import com.nesyou.popli.domain.cart.models.CartItem
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class CartRepositoryTest {
    @Test
    fun localItemsArePagedInOrderAndRemovalsStayHiddenWithoutNetwork() = runBlocking {
        val dao = MemoryCartDao()
        val client = client { error("Local cart reached network") }
        try {
            val repository = repository(client = client, dao = dao)
            assertTrue(repository.items().isEmpty())
            for (id in 7L downTo 1L) repository.upsertItem(item().copy(variantId = id))
            repository.removeItem(3)
            repository.setQuantity(variantId = 1, quantity = 3)
            val items = repository.items()
            assertEquals(listOf(1L, 2L, 4L, 5L, 6L, 7L), items.map { it.variantId })
            assertEquals(234003L, items.first().lineTotalMinor)
            assertEquals(CartAvailability.InsufficientStock, items.first().availability)
            assertEquals(3, dao.loadSizes.first())
            assertEquals(items, repository(client = client, dao = dao).items())
            repository.clearCart()
            assertTrue(repository.items().isEmpty())
            assertTrue(dao.getAll().all { it.quantity == 0 })
        } finally { client.close() }
    }

    @Test
    fun repositoryPagesWithoutCountsAndStopsAtTheLastItem() = runBlocking<Unit> {
        val dao = MemoryCartDao()
        val client = client { error("Local cart reached network") }
        try {
            val repository = repository(client = client, dao = dao)
            for (id in 1L..5L) repository.upsertItem(item().copy(variantId = id))
            repository.removeItem(2)
            val page = repository.getCartItems(page = 2, perPage = 3)
            assertEquals(listOf(5L), page.data.map { it.variantId })
            val first = repository.getCartItems(page = 1, perPage = 3)
            assertEquals(listOf(1L, 3L, 4L), first.data.map { it.variantId })
            assertTrue(first.hasNextPage)
            assertNull(page.total)
            assertEquals(2, page.currentPage)
            assertNull(page.lastPage)
            assertFalse(page.hasNextPage)
            assertEquals(3, page.perPage)
            assertTrue(repository.getCartItems(page = 3, perPage = 3).data.isEmpty())
            val exactLastPage = repository.getCartItems(page = 2, perPage = 2)
            assertEquals(listOf(4L, 5L), exactLastPage.data.map { it.variantId })
            assertFalse(exactLastPage.hasNextPage)
            repository.clearCart()
            val empty = repository.getCartItems(page = 1, perPage = 3)
            assertNull(empty.total)
            assertNull(empty.lastPage)
            assertFalse(empty.hasNextPage)
        } finally { client.close() }
    }

    @Test
    fun pagingRefreshesAfterLocalEdits() = runBlocking {
        val dao = MemoryCartDao()
        val client = client { error("Local cart reached network") }
        try {
            val repository = repository(client = client, dao = dao)
            repository.upsertItem(item())
            val items = CartItemsPager(repository)(pageSize = 2).flow.asSnapshot {
                repository.setQuantity(variantId = 41, quantity = 3)
                refresh()
            }
            assertEquals(3, items.single().quantity)
        } finally { client.close() }
    }

    @Test
    fun syncReadsStoredQuantitiesAndAcknowledgesRemovalsWithoutReplacingLocalItems() = runBlocking {
        val dao = MemoryCartDao()
        val client = client { request ->
            assertEquals("/api/v1/cart/sync", request.url.encodedPath)
            assertEquals(HttpMethod.Post, request.method)
            val payload = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            Uuid.parse(payload.getValue("operation_id").jsonPrimitive.content)
            assertEquals(
                Json.parseToJsonElement("""[{"variant_id":41,"quantity":2},{"variant_id":42,"quantity":0}]"""),
                payload["items"],
            )
        }
        try {
            val repository = repository(client = client, dao = dao)
            repository.upsertItem(item())
            repository.upsertItem(item().copy(variantId = 42))
            repository.removeItem(42)
            repository.syncCart()
            assertEquals(listOf(41L), dao.getAll().map { it.variantId })
            assertEquals(item().title, repository.items().single().title)
        } finally { client.close() }
    }

    @Test
    fun failedSyncPreservesItemsAndPendingRemovalsForRetry() = runBlocking {
        val dao = MemoryCartDao()
        val client = client(status = HttpStatusCode.Unauthorized)
        try {
            val repository = repository(client = client, dao = dao)
            repository.upsertItem(item())
            repository.removeItem(41)
            assertFailsWith<ClientRequestException> { repository.syncCart() }
            assertEquals(0, dao.get(41)?.quantity)
            assertTrue(repository.items().isEmpty())
        } finally { client.close() }
    }

    @Test
    fun editsDuringSyncRemainLocalAndAreSentByNextSync() = runBlocking {
        val dao = MemoryCartDao()
        lateinit var repository: CartRepositoryImpl
        var requests = 0
        val client = client { request ->
            val payload = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            val quantity = payload.getValue("items").jsonArray.single().jsonObject.getValue("quantity").jsonPrimitive.content
            assertEquals(if (requests == 0) "0" else "4", quantity)
            if (requests++ == 0) repository.upsertItem(item().copy(quantity = 4))
        }
        try {
            repository = repository(client = client, dao = dao)
            repository.upsertItem(item())
            repository.removeItem(41)
            repository.syncCart()
            assertEquals(4, repository.items().single().quantity)
            repository.syncCart()
            assertEquals(2, requests)
        } finally { client.close() }
    }

    @Test
    fun capacityIncludesPendingRemovalsUntilSyncAcknowledgesThem() = runBlocking {
        val dao = MemoryCartDao()
        var requestCount = 0
        val client = client { request ->
            val payload = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals(MAX_CART_ITEMS, payload.getValue("items").jsonArray.size)
            requestCount++
        }
        try {
            val repository = repository(client = client, dao = dao)
            repeat(MAX_CART_ITEMS) { repository.upsertItem(item().copy(variantId = it + 1L)) }
            repository.upsertItem(item().copy(variantId = 1, quantity = 4))
            assertEquals(4, dao.get(1)?.quantity)
            assertFailsWith<IllegalArgumentException> {
                repository.upsertItem(item().copy(variantId = MAX_CART_ITEMS + 1L))
            }
            repository.removeItem(1)
            assertFailsWith<IllegalArgumentException> {
                repository.upsertItem(item().copy(variantId = MAX_CART_ITEMS + 1L))
            }
            assertEquals(MAX_CART_ITEMS, dao.getAll().size)
            repository.syncCart()
            assertEquals(1, requestCount)
            repository.upsertItem(item().copy(variantId = MAX_CART_ITEMS + 1L))
            assertEquals(MAX_CART_ITEMS, dao.getAll().size)
        } finally { client.close() }
    }

    @Test
    fun daoRejectsNewItemAtCapacityWithoutChangingStoredItems() = runBlocking {
        val dao = MemoryCartDao()
        repeat(MAX_CART_ITEMS) { dao.upsert(item().copy(variantId = it + 1L).toEntity()) }
        val stored = dao.getAll()
        assertFailsWith<IllegalArgumentException> {
            dao.upsert(item().copy(variantId = MAX_CART_ITEMS + 1L).toEntity())
        }
        assertEquals(stored, dao.getAll())
    }

    @Test
    fun oversizedStoredCartIsNotSentOrTruncated() = runBlocking {
        val stored = List(MAX_CART_ITEMS + 1) { item().copy(variantId = it + 1L).toEntity() }
        val dao = MemoryCartDao(initialItems = stored)
        val client = client { error("Oversized cart reached network") }
        try {
            assertFailsWith<IllegalArgumentException> { repository(client = client, dao = dao).syncCart() }
            assertEquals(stored, dao.getAll())
        } finally { client.close() }
    }

    @Test
    fun invalidQuantityChangesAreRejectedWithoutChangingStoredCart() = runBlocking<Unit> {
        val dao = MemoryCartDao()
        val client = client { error("Local cart reached network") }
        try {
            val repository = repository(client = client, dao = dao)
            repository.upsertItem(item())
            for (quantity in listOf(-1, 10000)) {
                assertFailsWith<IllegalArgumentException> { repository.setQuantity(variantId = 41, quantity = quantity) }
            }
            assertEquals(2, repository.items().sumOf { it.quantity })
            repository.setQuantity(variantId = 41, quantity = 0)
            assertTrue(repository.items().isEmpty())
        } finally { client.close() }
    }

    @Test
    fun variantAttributesSurviveLocalEntityMapping() {
        val original = item()
        assertEquals("""{"size":"42"}""", original.toEntity().variantAttributes)
        assertEquals(original, original.toEntity().toDomain())
    }

    private suspend fun CartRepositoryImpl.items(): List<CartItem> =
        CartItemsPager(this)(pageSize = 2).flow.asSnapshot { appendScrollWhile { true } }

    private fun repository(client: HttpClient, dao: CartDao) = CartRepositoryImpl(
        httpClient = client,
        appDispatchers = AppDispatchers(),
        cartDao = dao,
    )

    private fun item() = CartItem(
        variantId = 41, offerId = 31, productId = 21, title = "Sneakers", imageUrl = null,
        variantName = "Size 42", variantAttributes = mapOf("size" to "42"), quantity = 2,
        unitPriceMinor = 78001, lineTotalMinor = 156002, currency = "MAD", availableStock = 2,
        availability = CartAvailability.Available,
    )

    private fun client(
        status: HttpStatusCode = HttpStatusCode.OK,
        check: suspend (HttpRequestData) -> Unit = {},
    ) = HttpClient(MockEngine { request ->
        check(request)
        respond(
            content = """{"success":true,"message":"OK","data":{"items":[],"item_count":0,"line_count":0,"totals":[]}}""",
            status = status,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }) {
        expectSuccess = true
        defaultRequest { url("https://example.com/api/v1/") }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
}

private class MemoryCartDao(initialItems: List<CartItemEntity> = emptyList()) : CartDao() {
    private var items = initialItems
    val loadSizes = mutableListOf<Int>()

    override suspend fun getItems(limit: Int, offset: Long): List<CartItemEntity> {
        loadSizes += limit
        return items.filter { it.quantity > 0 }.drop(offset.toInt()).take(limit)
    }

    private fun update(value: List<CartItemEntity>) {
        items = value
    }

    override suspend fun getAll() = items
    override suspend fun get(variantId: Long) = items.find { it.variantId == variantId }
    override suspend fun upsertRow(item: CartItemEntity) {
        update((items.filterNot { it.variantId == item.variantId } + item).sortedBy { it.variantId })
    }
    override suspend fun delete(variantId: Long) { update(items.filterNot { it.variantId == variantId }) }
    override suspend fun clear() { update(emptyList()) }
    override suspend fun setQuantity(variantId: Long, quantity: Int) {
        update(items.map { if (it.variantId == variantId) it.copy(quantity = quantity, lineTotalMinor = it.unitPriceMinor * quantity) else it })
    }
    override suspend fun markAllRemoved() { update(items.map { it.copy(quantity = 0, lineTotalMinor = 0) }) }
    override suspend fun deleteSyncedRemovals(variantIds: List<Long>) {
        update(items.filterNot { it.variantId in variantIds && it.quantity == 0 })
    }
}
