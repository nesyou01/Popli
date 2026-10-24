package com.nesyou.popli.data.core.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nesyou.popli.domain.models.CursorPage
import kotlinx.coroutines.CancellationException

class CursorPagingSource<T : Any>(
    private val loadPage: suspend (cursor: String?) -> CursorPage<T>,
) : PagingSource<String, T>() {
    override suspend fun load(params: LoadParams<String>): LoadResult<String, T> = try {
        val page = loadPage(params.key)

        LoadResult.Page(
            data = page.data,
            prevKey = page.previousCursor,
            nextKey = page.nextCursor,
        )
    } catch (exception: CancellationException) {
        LoadResult.Error(exception)
    } catch (exception: Exception) {
        LoadResult.Error(exception)
    }

    override fun getRefreshKey(state: PagingState<String, T>): String? = null
}
