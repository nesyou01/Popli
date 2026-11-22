package com.nesyou.popli.data.core.mappers

import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page

//
// Created by Youness Lagmah on 10/21/26.
//

fun <T, R> PageResponse<T>.toDomain(transform: (T) -> R): Page<R> = Page(
    data = ImmutableList(data.map(transform)),
    currentPage = meta.currentPage,
    lastPage = meta.lastPage,
    perPage = meta.perPage,
    total = meta.total,
)

fun <T, R> Api<List<T>>.toDomain(transform: (T) -> R): Page<R> {
    check(success)
    val items = requireNotNull(data)
    val pagination = requireNotNull(meta)
    return Page(
        data = ImmutableList(items.map(transform)),
        currentPage = pagination.page,
        lastPage = ((pagination.total + pagination.perPage - 1) / pagination.perPage)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt(),
        perPage = pagination.perPage,
        total = pagination.total,
    )
}

