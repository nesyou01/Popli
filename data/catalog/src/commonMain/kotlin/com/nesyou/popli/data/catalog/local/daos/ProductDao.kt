package com.nesyou.popli.data.catalog.local.daos

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nesyou.popli.data.catalog.local.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun get(productId: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :productId")
    fun observe(productId: Long): Flow<ProductEntity?>

    @Upsert
    suspend fun upsert(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun delete(productId: Long)
}
