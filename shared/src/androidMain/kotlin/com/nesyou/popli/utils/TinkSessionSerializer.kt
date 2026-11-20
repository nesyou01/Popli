package com.nesyou.popli.utils

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import okio.BufferedSink
import okio.BufferedSource
import okio.buffer
import okio.sink
import okio.source
import java.io.InputStream
import java.io.OutputStream

internal class TinkSessionSerializer<T>(
    private val serializer: OkioSerializer<T>,
    aead: () -> Aead,
) : OkioSerializer<T> {
    override val defaultValue: T get() = serializer.defaultValue

    private val encrypted by lazy {
        // The existing format uses a separate Keystore alias per file and empty associated data.
        AeadSerializer(
            aead = aead(),
            wrappedSerializer = object : Serializer<T> {
                override val defaultValue: T get() = serializer.defaultValue

                override suspend fun readFrom(input: InputStream): T =
                    serializer.readSession(input.source().buffer())

                override suspend fun writeTo(t: T, output: OutputStream) {
                    output.sink().buffer().use { serializer.writeTo(t, it) }
                }
            },
        )
    }

    override suspend fun readFrom(source: BufferedSource): T {
        if (source.exhausted()) throw CorruptionException("Empty session file")
        if (source.peek().readByte() != EncryptedVersion) return serializer.readSession(source)
        source.skip(1)
        return encrypted.readFrom(source.inputStream())
    }

    override suspend fun writeTo(t: T, sink: BufferedSink) {
        sink.writeByte(EncryptedVersion.toInt())
        encrypted.writeTo(t, sink.outputStream())
    }
}
