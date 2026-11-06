package com.nesyou.popli.data.catalog.local.daos

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nesyou.popli.data.catalog.local.entities.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY variant_id")
    suspend fun getAll(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items ORDER BY variant_id")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE variant_id = :variantId")
    suspend fun get(variantId: Long): CartItemEntity?

    @Upsert
    suspend fun upsert(items: List<CartItemEntity>)

    @Query("DELETE FROM cart_items WHERE variant_id = :variantId")
    suspend fun delete(variantId: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clear()
}
