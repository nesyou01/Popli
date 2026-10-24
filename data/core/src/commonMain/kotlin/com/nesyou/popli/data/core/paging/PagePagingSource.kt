package com.nesyou.popli.data.core.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nesyou.popli.domain.models.Page
import kotlinx.coroutines.CancellationException

class PagePagingSource<T : Any>(
    private val pageSize: Int = 20,
    private val loadPage: suspend (page: Int, perPage: Int) -> Page<T>,
) : PagingSource<Int, T>() {
    init {
        require(pageSize in 1..50) { "Page size must be between 1 and 50" }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> = try {
        val page = loadPage(params.key ?: 1, pageSize)
        LoadResult.Page(
            data = page.data,
            prevKey = if (page.currentPage > 1) page.currentPage - 1 else null,
            nextKey = if (page.hasNextPage) page.currentPage + 1 else null,
        )
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        LoadResult.Error(exception)
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchor) ?: return null
        return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
    }
}
