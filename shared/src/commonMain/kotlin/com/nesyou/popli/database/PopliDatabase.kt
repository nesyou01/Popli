package com.nesyou.popli.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import com.nesyou.popli.data.catalog.local.daos.CartDao
import com.nesyou.popli.data.catalog.local.daos.ProductDao
import com.nesyou.popli.data.catalog.local.entities.CartItemEntity
import com.nesyou.popli.data.catalog.local.entities.ProductEntity

@Database(
    entities = [ProductEntity::class, CartItemEntity::class],
    version = 3,
    exportSchema = true,
)
@ConstructedBy(PopliDatabaseConstructor::class)
abstract class PopliDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    abstract fun productDao(): ProductDao

    companion object {
        const val FILE_NAME = "popli.db"
    }
}
