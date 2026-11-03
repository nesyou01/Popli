package com.nesyou.popli.ui.home.sell

import com.nesyou.popli.ui.home.components.selectedDateInstant
import com.nesyou.popli.ui.home.components.selectedDateMillis
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class SellDateTest {
    @Test fun pickerRoundTripsDeviceLocalDateAndTime() {
        val zone = TimeZone.of("Africa/Casablanca")
        val instant = Instant.parse("2026-11-03T23:30:00Z")
        val date = selectedDateMillis(instant.toEpochMilliseconds(), zone)
        assertEquals(Instant.parse("2026-11-04T00:00:00Z").toEpochMilliseconds(), date)
        assertEquals(instant.toEpochMilliseconds(), selectedDateInstant(date, 0, 30, zone))
    }
}
