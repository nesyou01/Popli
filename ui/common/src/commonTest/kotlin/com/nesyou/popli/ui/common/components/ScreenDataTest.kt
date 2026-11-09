package com.nesyou.popli.ui.common.components

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenDataTest {
    @Test
    fun retainsSuccessfulDataWithoutLoadingAgain() = runBlocking {
        val state = ScreenData<String>()
        assertTrue(state.isLoading)
        state.load { "Loaded" }
        state.load { error("Must reuse retained data") }
        assertEquals("Loaded", state.data)
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        state.retry()
        assertEquals(0, state.retryAttempt)
    }

    @Test
    fun retriesFailuresAndIgnoresDuplicateRetryWhileLoading() = runBlocking {
        val state = ScreenData<String>()
        state.load { error("Offline") }
        assertNull(state.data)
        assertTrue(state.hasError)
        assertEquals("Offline", state.error?.message)
        assertFalse(state.isLoading)
        state.retry()
        state.retry()
        assertEquals(1, state.retryAttempt)
        assertTrue(state.isLoading)
        assertFalse(state.hasError)
        state.load { "Recovered" }
        assertEquals("Recovered", state.data)
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
    }

    @Test
    fun refreshKeepsExistingDataAndCanRetryARefreshFailure() = runBlocking {
        val state = ScreenData<String>()
        state.load { "Original" }
        state.refresh()
        assertEquals("Original", state.data)
        assertTrue(state.isLoading)
        state.load { error("Refresh failed") }
        assertEquals("Original", state.data)
        assertTrue(state.hasError)
        state.retry()
        state.load { "Updated" }
        assertEquals("Updated", state.data)
        assertFalse(state.hasError)
    }

    @Test
    fun retainsSuccessfulNullResults() = runBlocking {
        val state = ScreenData<String?>()
        state.load { null }
        state.load { error("Null is a valid loaded result") }
        assertNull(state.data)
        assertFalse(state.hasError)
        assertFalse(state.isLoading)
    }

    @Test
    fun cancellationPropagatesAndAllowsLoadingWhenResumed() = runBlocking {
        val state = ScreenData<String>()
        assertFailsWith<CancellationException> { state.load { throw CancellationException() } }
        assertFalse(state.hasError)
        assertFalse(state.isLoading)
        state.load { "Resumed" }
        assertEquals("Resumed", state.data)
    }
}
