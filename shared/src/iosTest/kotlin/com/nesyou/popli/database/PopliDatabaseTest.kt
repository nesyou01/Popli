package com.nesyou.popli.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.nesyou.popli.data.catalog.local.entities.ProductEntity
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalForeignApi::class)
class PopliDatabaseTest {

    @Test
    fun productBatchUpsertReplacesMatchingIdsAndDeletionPreservesOtherProducts() = runTest {
        withDatabasePath { path ->
            withDatabase(path) { database ->
                val dao = database.productDao()
                assertNull(dao.get(10))
                val original = product(id = 10)
                val other = product(id = 20)
                dao.upsert(listOf(original, other))
                val updated = original.copy(title = "Updated sneakers", priceMinor = 150000, cachedAt = 2000)
                dao.upsert(listOf(updated))
                assertEquals(updated, dao.get(10))
                dao.delete(10)
                assertNull(dao.get(10))
                assertEquals(other, dao.get(20))
                dao.delete(999)
                assertEquals(other, dao.get(20))
            }
        }
    }

    @Test
    fun productWithNoOfferOrImageSurvivesReopening() = runTest {
        withDatabasePath { path ->
            val summary = product(id = 10).copy(
                imageUrl = null,
                offerId = null,
                priceMinor = null,
                currency = null,
            )
            withDatabase(path) { database ->
                database.productDao().upsert(listOf(summary))
            }
            withDatabase(path) { database ->
                assertEquals(summary, database.productDao().get(10))
            }
        }
    }

    @Test
    fun productObserverReceivesInsertionUpdatesAndDeletion() = runTest {
        withDatabasePath { path ->
            withDatabase(path) { database ->
                val dao = database.productDao()
                val values = Channel<ProductEntity?>(capacity = Channel.BUFFERED)
                val collector = launch {
                    dao.observe(10).collect { values.send(it) }
                }
                try {
                    assertNull(values.receive())
                    val summary = product(id = 10)
                    dao.upsert(listOf(summary))
                    assertEquals(summary, values.receive())
                    val updated = summary.copy(title = "Updated sneakers")
                    dao.upsert(listOf(updated))
                    assertEquals(updated, values.receive())
                    dao.delete(10)
                    assertNull(values.receive())
                } finally {
                    collector.cancelAndJoin()
                    values.close()
                }
            }
        }
    }

    private fun product(id: Long) = ProductEntity(
        id = id,
        categoryId = 1,
        title = "Sneakers",
        imageUrl = "https://example.com/product.jpg",
        condition = "like_new",
        offerId = 30,
        priceMinor = 125000,
        currency = "MAD",
        cachedAt = 1000,
    )

    @Test
    fun dropsAllTablesWhenUpgradingWithoutAMigration() = runTest {
        assertDestructiveVersionChange(oldVersion = 1)
    }

    @Test
    fun dropsAllTablesWhenDowngradingWithoutAMigration() = runTest {
        assertDestructiveVersionChange(oldVersion = 4)
    }

    private suspend fun assertDestructiveVersionChange(oldVersion: Int) {
        withDatabasePath { path ->
            val connection = BundledSQLiteDriver().open(path)
            try {
                connection.execSQL("CREATE TABLE database_metadata (`key` TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)")
                connection.execSQL("INSERT INTO database_metadata VALUES ('legacy', 'old value')")
                connection.execSQL("CREATE TABLE obsolete_cache (id INTEGER PRIMARY KEY)")
                connection.execSQL("PRAGMA user_version = $oldVersion")
            } finally {
                connection.close()
            }
            withDatabase(path) { database ->
                assertNull(database.metadataDao().get("legacy"))
                val summary = product(id = 10)
                assertNull(database.productDao().get(10))
                database.productDao().upsert(listOf(summary))
                assertEquals(summary, database.productDao().get(10))
            }
            val reopened = BundledSQLiteDriver().open(path)
            try {
                val statement = reopened.prepare("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'obsolete_cache'")
                try {
                    assertFalse(statement.step())
                } finally {
                    statement.close()
                }
            } finally {
                reopened.close()
            }
        }
    }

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
