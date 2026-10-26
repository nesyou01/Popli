package com.nesyou.popli.ui.common.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.hours_ago
import com.nesyou.popli.resources.just_now
import com.nesyou.popli.resources.minutes_ago
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Composable
fun formatRelativeDate(value: String?): String {
    var date by remember { mutableStateOf<RelativeDate?>(null) }

    LaunchedEffect(value) {
        while (true) {
            val now = Clock.System.now()

            date =
                relativeDate(value = value, now = now, timeZone = TimeZone.currentSystemDefault())

            delay(1.minutes)
        }
    }

    val resource = when (date?.unit ?: return "") {
        RelativeDateUnit.Now -> return stringResource(Res.string.just_now)
        RelativeDateUnit.Minute -> Res.plurals.minutes_ago
        RelativeDateUnit.Hour -> Res.plurals.hours_ago
        RelativeDateUnit.DateTime -> return date!!.formattedDate
    }

    return pluralStringResource(resource, date!!.count, date!!.count)
}

private val dateTimeFormat = LocalDateTime.Format {
    date(LocalDate.Formats.ISO)
    char(' ')
    hour()
    char(':')
    minute()
}

internal enum class RelativeDateUnit { Now, Minute, Hour, DateTime }

internal data class RelativeDate(
    val unit: RelativeDateUnit,
    val count: Int = 0,
    val formattedDate: String = "",
)

internal fun relativeDate(value: String?, now: Instant, timeZone: TimeZone): RelativeDate? {
    if (value.isNullOrBlank()) return null
    val instant = try {
        DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET.parse(value.trim()).toInstantUsingOffset()
    } catch (_: IllegalArgumentException) {
        return null
    }
    val elapsed = now - instant
    if (elapsed > 12.hours) {
        return RelativeDate(
            unit = RelativeDateUnit.DateTime,
            formattedDate = dateTimeFormat.format(instant.toLocalDateTime(timeZone)),
        )
    }
    if (elapsed.inWholeMinutes < 1) return RelativeDate(unit = RelativeDateUnit.Now, count = 0)
    if (elapsed.inWholeHours < 1) {
        return RelativeDate(unit = RelativeDateUnit.Minute, count = elapsed.inWholeMinutes.toInt())
    }
    return RelativeDate(unit = RelativeDateUnit.Hour, count = elapsed.inWholeHours.toInt())
}
