package com.nesyou.popli.ui.common.utils

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DateFormattingTest {
    private val now = Instant.parse("2026-10-26T12:00:00Z")

    @Test
    fun elapsedTimeBoundaries() {
        val cases = listOf(
            0L to RelativeDate(unit = RelativeDateUnit.Now, count = 0),
            59L to RelativeDate(unit = RelativeDateUnit.Now, count = 0),
            60L to RelativeDate(unit = RelativeDateUnit.Minute, count = 1),
            120L to RelativeDate(unit = RelativeDateUnit.Minute, count = 2),
            3599L to RelativeDate(unit = RelativeDateUnit.Minute, count = 59),
            3600L to RelativeDate(unit = RelativeDateUnit.Hour, count = 1),
            7200L to RelativeDate(unit = RelativeDateUnit.Hour, count = 2),
            43199L to RelativeDate(unit = RelativeDateUnit.Hour, count = 11),
            43200L to RelativeDate(unit = RelativeDateUnit.Hour, count = 12),
            43201L to RelativeDate(unit = RelativeDateUnit.DateTime, formattedDate = "2026-10-25 23:59"),
            86400L to RelativeDate(unit = RelativeDateUnit.DateTime, formattedDate = "2026-10-25 12:00"),
        )
        cases.forEach { (seconds, expected) ->
            assertEquals(expected, format(value = (now - seconds.seconds).toString()), "Elapsed: $seconds")
        }
    }

    @Test
    fun olderDatesUseLocalDateTime() {
        assertEquals(
            RelativeDate(unit = RelativeDateUnit.DateTime, formattedDate = "2025-10-26 12:00"),
            format("2025-10-26T12:00:00Z"),
        )
        assertEquals(
            RelativeDate(unit = RelativeDateUnit.DateTime, formattedDate = "2026-10-25 13:05"),
            relativeDate(
                value = "2026-10-25T12:05:00Z",
                now = now,
                timeZone = TimeZone.of("+01:00"),
            ),
        )
    }

    @Test
    fun equivalentOffsetsAndFractionalSeconds() {
        assertEquals(format("2026-10-26T11:58:00Z"), format("2026-10-26T12:58:00+01:00"))
        assertEquals(RelativeDate(unit = RelativeDateUnit.Minute, count = 1), format("2026-10-26T11:58:59.500000Z"))
    }

    @Test
    fun invalidMissingAndFutureDates() {
        listOf(null, "", "invalid", "2026-13-32T12:00:00Z").forEach { assertNull(format(it)) }
        assertEquals(RelativeDate(unit = RelativeDateUnit.Now, count = 0), format("2026-10-27T12:00:00Z"))
    }

    private fun format(value: String?) = relativeDate(value = value, now = now, timeZone = TimeZone.UTC)
}
