package com.nesyou.popli.data.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface DatabaseMetadataDao {
    @Query("SELECT value FROM database_metadata WHERE `key` = :key")
    suspend fun get(key: String): String?

    @Upsert
    suspend fun upsert(metadata: DatabaseMetadata)

    @Query("DELETE FROM database_metadata WHERE `key` = :key")
    suspend fun delete(key: String)
}
