package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

internal fun formatBid(minor: Long?, currency: String?): String {
    if (minor == null)
        return "0"

    val fraction = (minor % 100).toString().padStart(2, '0')
    return "${minor / 100}.$fraction $currency"
}

@Composable
internal fun remainingTime(endsAt: String): String {
    var now by remember(endsAt) { mutableStateOf(Clock.System.now()) }

    LaunchedEffect(endsAt) {
        while (true) {
            now = Clock.System.now()
            delay(1_000.milliseconds)
        }
    }

    val end = runCatching { Instant.parse(endsAt) }.getOrNull() ?: return endsAt
    val seconds = (end - now).inWholeSeconds.coerceAtLeast(0)
    return "${seconds / 3600}:${
        (seconds / 60 % 60).toString().padStart(2, '0')
    }:${(seconds % 60).toString().padStart(2, '0')}"
}
