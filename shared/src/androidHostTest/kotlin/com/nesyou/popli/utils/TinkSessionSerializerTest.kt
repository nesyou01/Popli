package com.nesyou.popli.utils

import androidx.datastore.core.CorruptionException
import com.google.crypto.tink.subtle.AesGcmJce
import com.nesyou.popli.data.user.local.UserSettingsSerializer
import com.nesyou.popli.data.user.local.models.UserSession
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okio.Buffer
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TinkSessionSerializerTest {
    @Test
    fun readsExistingAndroidSessionsAndWritesTheSameFormat() = runBlocking {
        val key = ByteArray(32) { it.toByte() }
        val serializer = TinkSessionSerializer(
            serializer = UserSettingsSerializer(Json),
            aead = { AesGcmJce(key) },
        )
        val session = UserSession(token = "access", refreshToken = "refresh", sessionId = "session")
        val legacyCipher = Cipher.getInstance("AES/GCM/NoPadding")
        legacyCipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"))
        val legacy = Buffer()
            .writeByte(1)
            .write(legacyCipher.iv)
            .write(legacyCipher.doFinal(Json.encodeToString(session).encodeToByteArray()))
        assertEquals(session, serializer.readFrom(legacy))

        val plaintext = Buffer().writeUtf8("""{"token":"legacy-access"}""")
        assertEquals(UserSession(token = "legacy-access"), serializer.readFrom(plaintext))

        val updated = Buffer()
        serializer.writeTo(session, updated)
        assertEquals(1, updated.readByte().toInt())
        val iv = updated.readByteArray(12)
        val ciphertext = updated.readByteArray()
        legacyCipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        assertEquals(Json.encodeToString(session), legacyCipher.doFinal(ciphertext).decodeToString())
        ciphertext[ciphertext.lastIndex] = (ciphertext.last().toInt() xor 1).toByte()
        assertFailsWith<CorruptionException> {
            serializer.readFrom(Buffer().writeByte(1).write(iv).write(ciphertext))
        }
        Unit
    }
}
