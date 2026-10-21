package com.nesyou.popli.domain.models

data class Page<out T>(
    val data: ImmutableList<T>,
    val currentPage: Int,
    val lastPage: Int,
    val perPage: Int,
    val total: Long,
) {
    val hasNextPage: Boolean get() = currentPage < lastPage
}
