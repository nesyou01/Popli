package com.nesyou.popli.utils

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp

actual val NetworkEngineFactory: HttpClientEngineFactory<*>
    get() = OkHttp