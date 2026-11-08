package com.nesyou.popli.ui.common.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BannerDestinationTest {
    @Test
    fun allowsAbsoluteWebDestinations() {
        assertEquals("https://example.com/offers?id=8", bannerDestination("https://example.com/offers?id=8"))
        assertEquals("http://localhost/sale", bannerDestination("  http://localhost/sale  "))
    }

    @Test
    fun ignoresMissingMalformedAndUnsupportedDestinations() {
        listOf(null, "", " ", "/offers", "javascript:alert(1)", "file:///tmp/banner", "https://", "https:///offers", "https://?sale=true", "https://#sale", "not a URL")
            .forEach { assertNull(bannerDestination(it), it) }
    }
}
