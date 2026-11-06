package com.nesyou.popli.domain.models

data class Page<out T>(
    val data: ImmutableList<T>,
    val currentPage: Int,
    val lastPage: Int? = null,
    val perPage: Int,
    val total: Long? = null,
    val hasNextPage: Boolean = lastPage != null && currentPage < lastPage,
)
