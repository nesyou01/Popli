package com.nesyou.popli.ui.common.utils

import io.ktor.http.URLProtocol
import io.ktor.http.Url

internal fun bannerDestination(value: String?): String? {
    val destination = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (destination.any { it.isWhitespace() }) return null
    if (!destination.startsWith("http://", ignoreCase = true) &&
        !destination.startsWith("https://", ignoreCase = true)
    ) return null
    val authority = destination.substringAfter("://").takeWhile { it != '/' && it != '?' && it != '#' }
    if (authority.isEmpty()) return null
    val url = try {
        Url(destination)
    } catch (_: IllegalArgumentException) {
        return null
    }
    return destination.takeIf {
        (url.protocol == URLProtocol.HTTP || url.protocol == URLProtocol.HTTPS) && url.host.isNotBlank()
    }
}
