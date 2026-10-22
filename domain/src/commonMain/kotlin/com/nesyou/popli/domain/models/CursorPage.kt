package com.nesyou.popli.domain.models

data class CursorPage<out T>(
    val data: ImmutableList<T>,
    val nextCursor: String?,
    val previousCursor: String?,
) {
    val hasNextPage: Boolean get() = nextCursor != null
}
