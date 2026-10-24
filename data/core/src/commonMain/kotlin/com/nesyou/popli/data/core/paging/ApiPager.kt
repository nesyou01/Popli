package com.nesyou.popli.data.core.paging

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.nesyou.popli.domain.models.CursorPage
import com.nesyou.popli.domain.models.Page

fun <T : Any> pagePager(
    pageSize: Int = 20,
    loadPage: suspend (page: Int, perPage: Int) -> Page<T>,
): Pager<Int, T> {
    return Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { PagePagingSource(pageSize = pageSize, loadPage = loadPage) },
    )
}

fun <T : Any> cursorPager(
    pageSize: Int = 20,
    loadPage: suspend (cursor: String?) -> CursorPage<T>,
): Pager<String, T> {

    return Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { CursorPagingSource(loadPage = loadPage) },
    )
}
