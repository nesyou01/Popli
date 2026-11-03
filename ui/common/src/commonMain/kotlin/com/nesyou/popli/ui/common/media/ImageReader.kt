package com.nesyou.popli.ui.common.media

import kotlinx.io.Buffer
import kotlinx.io.RawSource
import kotlinx.io.readByteArray

private const val MAX_IMAGE_BYTES = 5 * 1024 * 1024

internal fun readImageBytes(source: RawSource): ByteArray = source.use {
    val buffer = Buffer()
    while (true) {
        val read = it.readAtMostTo(
            sink = buffer,
            byteCount = minOf(8192L, MAX_IMAGE_BYTES + 1L - buffer.size),
        )
        if (read == -1L) break
        require(buffer.size <= MAX_IMAGE_BYTES)
    }
    require(buffer.size > 0)
    buffer.readByteArray()
}
