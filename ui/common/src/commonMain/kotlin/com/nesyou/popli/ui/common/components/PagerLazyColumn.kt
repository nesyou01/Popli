package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING

@Composable
fun <T : Any> PagerLazyColumn(
    items: LazyPagingItems<T>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = SCREEN_CONTENT_PADDING,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(14.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    skeleton: @Composable () -> Unit = { PagingLoadingIndicator() },
    error: @Composable LazyItemScope.() -> Unit = {
        ErrorState(
            onRetry = items::retry,
            modifier = Modifier
                .fillParentMaxSize()
        )
    },
    empty: @Composable LazyItemScope.() -> Unit = {
        EmptyState(
            modifier = Modifier
                .fillParentMaxSize()
        )
    },
    loadError: @Composable () -> Unit = { PagingLoadError(onRetry = items::retry) },
    content: LazyListScope.(items: LazyPagingItems<T>) -> Unit,
) {
    val refresh = items.loadState.refresh
    val append = items.loadState.append
    val isEmpty = items.itemCount == 0

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
    ) {
        if (isEmpty) {
            when (refresh) {
                is LoadState.Loading -> items(
                    count = 6,
                    key = { "paging:refreshSkeleton:$it" },
                    contentType = { "paging:skeleton" },
                ) {
                    skeleton()
                }

                is LoadState.Error -> item(key = "paging:refreshError") {
                    error()
                }

                is LoadState.NotLoading -> item(key = "paging:empty") {
                    empty()
                }
            }
        } else if (refresh is LoadState.Error) {
            item(key = "paging:refreshError") { loadError() }
        }

        content(items)

        if (!isEmpty && refresh is LoadState.NotLoading) {
            when (append) {
                is LoadState.Loading -> items(
                    count = 4,
                    key = { "paging:appendSkeleton:$it" },
                    contentType = { "paging:skeleton" },
                ) {
                    skeleton()
                }

                is LoadState.Error -> item(key = "paging:appendError") { loadError() }
                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
fun <T : Any> RefreshablePagerLazyColumn(
    items: LazyPagingItems<T>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = SCREEN_CONTENT_PADDING,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(14.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    skeleton: @Composable () -> Unit = { PagingLoadingIndicator() },
    error: @Composable LazyItemScope.() -> Unit = {
        ErrorState(onRetry = items::retry, modifier = Modifier.fillParentMaxSize())
    },
    empty: @Composable LazyItemScope.() -> Unit = {
        EmptyState(onRefresh = items::refresh, modifier = Modifier.fillParentMaxSize())
    },
    loadError: @Composable () -> Unit = { PagingLoadError(onRetry = items::retry) },
    content: LazyListScope.(items: LazyPagingItems<T>) -> Unit,
) {
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = items.loadState.refresh is LoadState.Loading && items.itemCount > 0,
        onRefresh = items::refresh,
    ) {
        PagerLazyColumn(
            items = items,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            skeleton = skeleton,
            error = error,
            empty = empty,
            loadError = loadError,
            content = content,
        )
    }
}

@Composable
private fun PagingLoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun PagingLoadError(onRetry: () -> Unit) {
    ErrorState(onRetry = onRetry)
}
