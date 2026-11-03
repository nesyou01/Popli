package com.nesyou.popli.ui.home.components

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

internal fun selectedDateMillis(value: Long, zone: TimeZone): Long =
    Instant.fromEpochMilliseconds(value).toLocalDateTime(zone).date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

internal fun selectedDateInstant(dateMillis: Long, hour: Int, minute: Int, zone: TimeZone): Long {
    val date = Instant.fromEpochMilliseconds(dateMillis).toLocalDateTime(TimeZone.UTC).date
    return LocalDateTime(date.year, date.month, date.day, hour, minute).toInstant(zone).toEpochMilliseconds()
}
