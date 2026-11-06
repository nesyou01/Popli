package com.nesyou.popli.data.core.database

import androidx.room.Room
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalForeignApi::class)
class PopliDatabaseTest {

    @Test
    fun metadataCanBeReplacedAndDeletedWithoutAffectingOtherKeys() = runTest {
        withDatabasePath { path ->
            withDatabase(path) { database ->
                val dao = database.metadataDao()
                assertNull(dao.get("missing"))
                dao.upsert(DatabaseMetadata(key = "sync", value = "first"))
                dao.upsert(DatabaseMetadata(key = "other", value = "keep"))
                dao.upsert(DatabaseMetadata(key = "sync", value = "second"))
                assertEquals("second", dao.get("sync"))
                dao.delete("sync")
                assertNull(dao.get("sync"))
                assertEquals("keep", dao.get("other"))
                dao.delete("missing")
            }
        }
    }

    @Test
    fun metadataSurvivesClosingAndReopeningTheDatabase() = runTest {
        withDatabasePath { path ->
            withDatabase(path) { database ->
                database.metadataDao().upsert(DatabaseMetadata(key = "sync", value = "persisted"))
            }
            withDatabase(path) { database ->
                assertEquals("persisted", database.metadataDao().get("sync"))
            }
        }
    }

    private fun openDatabase(path: String): PopliDatabase =
        createPopliDatabase(Room.databaseBuilder<PopliDatabase>(name = path))

    private suspend fun withDatabase(path: String, block: suspend (PopliDatabase) -> Unit) {
        val database = openDatabase(path)
        try {
            block(database)
        } finally {
            database.close()
        }
    }

    private suspend fun withDatabasePath(block: suspend (String) -> Unit) {
        val directory = NSTemporaryDirectory() + NSUUID().UUIDString
        check(
            NSFileManager.defaultManager.createDirectoryAtPath(
                path = directory,
                withIntermediateDirectories = true,
                attributes = null,
                error = null,
            )
        )
        try {
            block("$directory/test.db")
        } finally {
            NSFileManager.defaultManager.removeItemAtPath(path = directory, error = null)
        }
    }
}
