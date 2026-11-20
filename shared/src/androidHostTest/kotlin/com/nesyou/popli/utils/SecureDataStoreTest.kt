package com.nesyou.popli.utils

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.DataStoreFactory
import com.nesyou.popli.data.user.di.DataUserComponent
import com.nesyou.popli.data.user.local.UserSettingsSerializer
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.Path.Companion.toPath
import java.nio.file.Files
import java.nio.file.Path
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SecureDataStoreTest {
    @Test
    fun encryptsLegacyCredentialsOnFirstReadAndPersistsTheRotatedPairTogether() = runBlocking {
        val file = Files.createTempFile("popli-session-test", ".data")
        try {
            Files.writeString(file, """{"token":"legacy-access"}""")
            val key = KeyGenerator.getInstance("AES").generateKey()
            fun factoryFor(path: Path): DataStoreFactory = object : DataStoreFactory {
                override fun <T> createSecure(
                    serializer: OkioSerializer<T>,
                    fileName: String,
                ): DataStore<T> {
                    val storage = OkioStorage(
                        fileSystem = FileSystem.SYSTEM,
                        serializer = SecureSerializer(
                            serializer = serializer,
                            encrypt = { plaintext ->
                                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                                cipher.init(Cipher.ENCRYPT_MODE, key)
                                cipher.iv + cipher.doFinal(plaintext)
                            },
                            decrypt = { ciphertext ->
                                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, ciphertext, 0, 12))
                                cipher.doFinal(ciphertext, 12, ciphertext.size - 12)
                            },
                        ),
                        producePath = { path.toString().toPath() },
                    )
                    return DataStore.Builder(storage = storage, context = AppDispatchers().io + SupervisorJob())
                        .build()
                }
            }
            val serializer = UserSettingsSerializer(Json)
            val component = object : DataUserComponent {}
            val store = component.provideUserSessionDataStore(
                dataStoreFactory = factoryFor(file),
                serializer = serializer,
            )
            val migrated = store.data.first()
            assertEquals("legacy-access", migrated.token)
            assertNull(migrated.refreshToken)
            assertNotNull(migrated.sessionId)
            assertFalse(Files.readAllBytes(file).decodeToString().contains("legacy-access"))

            val rotated = store.updateData { it.copy(token = "rotated-access", refreshToken = "rotated-refresh") }
            val persistedBytes = Files.readAllBytes(file)
            assertFalse(persistedBytes.decodeToString().contains("rotated-access"))
            assertFalse(persistedBytes.decodeToString().contains("rotated-refresh"))
            val reopenedFile = Files.createTempFile("popli-session-reopen-test", ".data")
            try {
                Files.write(reopenedFile, persistedBytes)
                val reopened = component.provideUserSessionDataStore(
                    dataStoreFactory = factoryFor(reopenedFile),
                    serializer = serializer,
                )
                assertEquals(rotated, reopened.data.first())
            } finally {
                Files.deleteIfExists(reopenedFile)
            }
        } finally {
            Files.deleteIfExists(file)
        }
    }
}
