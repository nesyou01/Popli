package com.nesyou.popli.database

import androidx.room.RoomDatabaseConstructor

@Suppress("KotlinNoActualForExpect")
expect object PopliDatabaseConstructor : RoomDatabaseConstructor<PopliDatabase> {
    override fun initialize(): PopliDatabase
}
