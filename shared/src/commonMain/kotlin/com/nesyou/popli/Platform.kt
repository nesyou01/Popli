package com.nesyou.popli

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform