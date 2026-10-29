package com.nesyou.popli.ui.common.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

fun formatBid(minor: Long?, currency: String?): String {
    if (minor == null)
        return "0"

    val fraction = (minor % 100).toString().padStart(2, '0')
    return "${minor / 100}.$fraction $currency"
}

@Composable
fun remainingTime(endsAt: String): String? {
    val result = produceState<String?>(initialValue = null, key1 = endsAt) {
        val end = runCatching { Instant.parse(endsAt) }.getOrNull()
            ?: return@produceState

        while (true) {
            val seconds = (end - Clock.System.now()).inWholeSeconds.coerceAtLeast(0)
            val hours = seconds / 3600
            val minutes = seconds / 60 % 60
            val remainingSeconds = seconds % 60
            value = when {
                hours > 0 -> "${hours}h ${minutes.toString().padStart(2, '0')}m"
                minutes > 0 -> "${minutes}m ${remainingSeconds.toString().padStart(2, '0')}s"
                else -> "${remainingSeconds}s"
            }
            if (seconds == 0L) break
            delay(1_000.milliseconds)
        }
    }

    return result.value
}
