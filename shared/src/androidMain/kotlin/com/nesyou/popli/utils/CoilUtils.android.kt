package com.nesyou.popli.utils

import coil3.map.Mapper

actual val PlatformMappers: List<Mapper<String, String>>
    get() = listOf(LocalhostMapper())