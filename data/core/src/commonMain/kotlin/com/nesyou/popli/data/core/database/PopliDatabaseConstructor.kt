package com.nesyou.popli.data.core.database

import androidx.room.RoomDatabaseConstructor

@Suppress("KotlinNoActualForExpect")
expect object PopliDatabaseConstructor : RoomDatabaseConstructor<PopliDatabase> {
    override fun initialize(): PopliDatabase
}
