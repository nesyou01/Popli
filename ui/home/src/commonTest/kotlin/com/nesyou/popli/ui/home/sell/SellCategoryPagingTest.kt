package com.nesyou.popli.ui.home.sell

import androidx.paging.LoadState
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.nesyou.popli.data.home.paging.CategoryPager
import com.nesyou.popli.domain.home.models.Category
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SellCategoryPagingTest {
    @Test
    fun loadsNextPageOnAccessAndKeepsCategoryAttributes() = runTest {
        val repository = PresenterHomeRepositoryFake()
        val items = object : PagingDataPresenter<Category>(mainContext = coroutineContext) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Category>) = Unit
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            CategoryPager(repository)().flow.collectLatest(items::collectFrom)
        }
        runCurrent()
        assertEquals(listOf(1), repository.requestedPages)
        assertEquals(8, items.size)
        items[7]
        runCurrent()
        assertEquals(listOf(1, 2), repository.requestedPages)
        assertEquals(10, items.size)
        assertEquals("size", items.peek(8)?.attributes?.single()?.key)
        assertTrue(items.loadStateFlow.value!!.append.endOfPaginationReached)
    }

    @Test
    fun failedAppendKeepsLoadedItemsAndRetriesTheSamePage() = runTest {
        val repository = PresenterHomeRepositoryFake().apply { failedPage = 2 }
        val items = object : PagingDataPresenter<Category>(mainContext = coroutineContext) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Category>) = Unit
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            CategoryPager(repository)().flow.collectLatest(items::collectFrom)
        }
        runCurrent()
        items[7]
        runCurrent()
        assertEquals(8, items.size)
        assertIs<LoadState.Error>(items.loadStateFlow.value?.append)
        repository.failedPage = null
        items.retry()
        runCurrent()
        assertEquals(listOf(1, 2, 2), repository.requestedPages)
        assertEquals(10, items.size)
    }

    @Test
    fun failedInitialLoadCanRetry() = runTest {
        val repository = PresenterHomeRepositoryFake().apply { failedPage = 1 }
        val items = object : PagingDataPresenter<Category>(mainContext = coroutineContext) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Category>) = Unit
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            CategoryPager(repository)().flow.collectLatest(items::collectFrom)
        }
        runCurrent()
        assertIs<LoadState.Error>(items.loadStateFlow.value?.refresh)
        repository.failedPage = null
        items.retry()
        runCurrent()
        assertEquals(listOf(1, 1), repository.requestedPages)
        assertEquals(8, items.size)
    }
}
