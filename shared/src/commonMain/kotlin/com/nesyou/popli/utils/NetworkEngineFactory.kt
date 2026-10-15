package com.nesyou.popli.utils

import io.ktor.client.engine.HttpClientEngineFactory

expect val NetworkEngineFactory: HttpClientEngineFactory<*>