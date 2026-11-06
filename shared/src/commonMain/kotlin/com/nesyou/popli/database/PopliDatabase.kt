package com.nesyou.popli.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import com.nesyou.popli.data.catalog.local.daos.ProductDao
import com.nesyou.popli.data.catalog.local.entities.ProductEntity

@Database(
    entities = [ProductEntity::class],
    version = 2,
    exportSchema = true,
)
@ConstructedBy(PopliDatabaseConstructor::class)
abstract class PopliDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        const val FILE_NAME = "popli.db"
    }
}
