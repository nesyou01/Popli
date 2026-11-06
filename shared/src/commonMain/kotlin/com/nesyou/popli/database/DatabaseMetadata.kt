package com.nesyou.popli.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "database_metadata")
data class DatabaseMetadata(
    @PrimaryKey val key: String,
    val value: String,
)
