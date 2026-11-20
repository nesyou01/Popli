package com.nesyou.popli.utils

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import kotlinx.serialization.SerializationException
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource

internal class SecureSerializer<T>(
    private val serializer: OkioSerializer<T>,
    private val encrypt: (ByteArray) -> ByteArray,
    private val decrypt: (ByteArray) -> ByteArray,
) : OkioSerializer<T> {
    override val defaultValue: T get() = serializer.defaultValue

    override suspend fun readFrom(source: BufferedSource): T {
        if (source.exhausted()) throw CorruptionException("Empty session file")
        val contents = if (source.peek().readByte() == EncryptedVersion) {
            source.skip(1)
            Buffer().write(decrypt(source.readByteArray()))
        } else {
            source
        }
        return serializer.readSession(contents)
    }

    override suspend fun writeTo(t: T, sink: BufferedSink) {
        val plaintext = Buffer()
        serializer.writeTo(t, plaintext)
        sink.writeByte(EncryptedVersion.toInt())
        sink.write(encrypt(plaintext.readByteArray()))
    }
}

internal suspend fun <T> OkioSerializer<T>.readSession(source: BufferedSource): T =
    try {
        readFrom(source)
    } catch (error: SerializationException) {
        throw CorruptionException(message = "Invalid session data", cause = error)
    }

internal const val EncryptedVersion: Byte = 1
