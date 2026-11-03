package com.nesyou.popli.ui.common.media

import kotlinx.io.Buffer
import kotlinx.io.RawSource
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ImageReaderTest {
    @Test
    fun preservesPhotoBytesAndClosesSource() {
        val source = PhotoSource(byteArrayOf(1, 2, 3))
        assertContentEquals(byteArrayOf(1, 2, 3), readImageBytes(source))
        assertTrue(source.closed)
    }

    @Test
    fun acceptsPhotoAtUploadSizeLimit() {
        val source = PhotoSource(ByteArray(5 * 1024 * 1024) { 42 })
        assertEquals(5 * 1024 * 1024, readImageBytes(source).size)
        assertTrue(source.closed)
    }

    @Test
    fun rejectsOversizedPhotosWithoutReadingTheRest() {
        val source = PhotoSource(ByteArray(6 * 1024 * 1024))
        assertFailsWith<IllegalArgumentException> { readImageBytes(source) }
        assertTrue(source.readBytes <= 5 * 1024 * 1024 + 1)
        assertTrue(source.closed)
    }

    @Test
    fun rejectsEmptyPhotoAndClosesSource() {
        val source = PhotoSource(byteArrayOf())
        assertFailsWith<IllegalArgumentException> { readImageBytes(source) }
        assertTrue(source.closed)
    }
}

private class PhotoSource(bytes: ByteArray) : RawSource {
    private val buffer = Buffer().apply { write(bytes) }
    var readBytes = 0L
    var closed = false
    override fun readAtMostTo(sink: Buffer, byteCount: Long): Long =
        buffer.readAtMostTo(sink = sink, byteCount = byteCount).also { if (it > 0) readBytes += it }
    override fun close() { closed = true; buffer.close() }
}
