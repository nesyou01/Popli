package com.nesyou.popli.data.catalog.local.daos

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.nesyou.popli.data.catalog.constants.CartConstants.MAX_CART_ITEMS
import com.nesyou.popli.data.catalog.local.entities.CartItemEntity

@Dao
abstract class CartDao {
    @Query("SELECT * FROM cart_items ORDER BY variant_id")
    abstract suspend fun getAll(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE quantity > 0 ORDER BY variant_id LIMIT :limit OFFSET :offset")
    abstract suspend fun getItems(limit: Int, offset: Long): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE variant_id = :variantId")
    abstract suspend fun get(variantId: Long): CartItemEntity?

    @Transaction
    open suspend fun upsert(item: CartItemEntity) {
        val variantIds = getAll().mapTo(mutableSetOf()) { it.variantId }
        variantIds.add(item.variantId)
        require(variantIds.size <= MAX_CART_ITEMS) { "Cart cannot contain more than $MAX_CART_ITEMS items" }
        upsertRow(item)
    }

    @Upsert
    protected abstract suspend fun upsertRow(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity, line_total_minor = unit_price_minor * :quantity WHERE variant_id = :variantId")
    abstract suspend fun setQuantity(variantId: Long, quantity: Int)

    @Query("UPDATE cart_items SET quantity = 0, line_total_minor = 0")
    abstract suspend fun markAllRemoved()

    @Query("DELETE FROM cart_items WHERE variant_id IN (:variantIds) AND quantity = 0")
    abstract suspend fun deleteSyncedRemovals(variantIds: List<Long>)

    @Query("DELETE FROM cart_items WHERE variant_id = :variantId")
    abstract suspend fun delete(variantId: Long)

    @Query("DELETE FROM cart_items")
    abstract suspend fun clear()
}
