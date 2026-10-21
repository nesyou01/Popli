package com.nesyou.popli.data.core.mappers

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

