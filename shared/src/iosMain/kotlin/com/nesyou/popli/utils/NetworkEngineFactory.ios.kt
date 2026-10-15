package com.nesyou.popli.utils

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.darwin.Darwin

actual val NetworkEngineFactory: HttpClientEngineFactory<*>
    get() = Darwin