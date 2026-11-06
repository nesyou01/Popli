package com.nesyou.popli.data.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DatabaseMetadata::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(PopliDatabaseConstructor::class)
abstract class PopliDatabase : RoomDatabase() {
    abstract fun metadataDao(): DatabaseMetadataDao

    companion object {
        const val FILE_NAME = "popli.db"
    }
}
