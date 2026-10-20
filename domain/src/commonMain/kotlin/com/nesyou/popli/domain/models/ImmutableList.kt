package com.nesyou.popli.domain.models

class ImmutableList<out T>(private val content: List<T> = emptyList()) : AbstractList<T>() {

    override val size: Int get() = content.size

    override fun get(index: Int): T = content[index]
}
