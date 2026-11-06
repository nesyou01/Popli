package com.nesyou.popli.data.catalog.repositories

import com.nesyou.popli.data.catalog.constants.CartConstants.MAX_CART_ITEMS
import com.nesyou.popli.data.catalog.local.daos.CartDao
import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.mappers.toEntity
import com.nesyou.popli.data.catalog.requests.CartChangeRequest
import com.nesyou.popli.data.catalog.requests.SyncCartRequest
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.domain.cart.models.CartItem
import com.nesyou.popli.domain.cart.repositories.CartRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject
import kotlin.uuid.Uuid

@Inject
class CartRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val cartDao: CartDao,
) : CartRepository {
    private val syncMutex = Mutex()

    override suspend fun getCartItems(page: Int, perPage: Int): Page<CartItem> =
        withContext(appDispatchers.io) {
            val items = cartDao.getItems(
                limit = perPage + 1,
                offset = (page - 1L) * perPage,
            )
            Page(
                data = ImmutableList(items.take(perPage).map { it.toDomain() }),
                currentPage = page,
                perPage = perPage,
                hasNextPage = items.size > perPage,
            )
        }

    override suspend fun upsertItem(item: CartItem) = withContext(appDispatchers.io) {
        cartDao.upsert(
            item.copy(
                lineTotalMinor = item.unitPriceMinor * item.quantity
            ).toEntity()
        )
    }

    override suspend fun setQuantity(variantId: Long, quantity: Int) =
        withContext(appDispatchers.io) {
            cartDao.setQuantity(variantId = variantId, quantity = quantity)
        }

    override suspend fun removeItem(variantId: Long) =
        setQuantity(variantId = variantId, quantity = 0)

    override suspend fun clearCart() = withContext(appDispatchers.io) {
        cartDao.markAllRemoved()
    }

    override suspend fun syncCart() = withContext(appDispatchers.io) {
        syncMutex.withLock {
            val items = cartDao.getAll()
            require(items.size <= MAX_CART_ITEMS) { "Cart cannot contain more than $MAX_CART_ITEMS items" }
            if (items.isEmpty()) return@withLock
            val response = httpClient.post("cart/sync") {
                contentType(ContentType.Application.Json)
                setBody(
                    SyncCartRequest(
                        operationId = Uuid.random().toString(),
                        items = items.map {
                            CartChangeRequest(
                                variantId = it.variantId,
                                quantity = it.quantity,
                            )
                        },
                    )
                )
            }.body<Api<Unit>>()
            check(response.success)
            cartDao.deleteSyncedRemovals(items.filter { it.quantity == 0 }.map { it.variantId })
        }
    }
}
