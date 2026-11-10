package com.nesyou.popli.ui.common.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.slack.circuit.retained.rememberRetained
import kotlinx.coroutines.CancellationException

@Stable
class ScreenData<T> internal constructor() {
    var data: T? by mutableStateOf(null)
        private set

    var error: Exception? by mutableStateOf(null)
        private set

    val hasError: Boolean get() = error != null

    var isLoading: Boolean by mutableStateOf(true)
        private set

    internal var retryAttempt by mutableStateOf(0)
        private set

    private var hasLoaded = false

    fun retry() {
        if (isLoading || !hasError) return
        refresh()
    }

    fun refresh() {
        if (isLoading) return
        Snapshot.withMutableSnapshot {
            hasLoaded = false
            isLoading = true
            error = null
            retryAttempt++
        }
    }

    internal suspend fun load(loader: suspend () -> T) {
        if (hasLoaded) return
        Snapshot.withMutableSnapshot {
            isLoading = true
            error = null
        }
        try {
            val result = loader()
            Snapshot.withMutableSnapshot {
                data = result
                hasLoaded = true
                isLoading = false
            }
        } catch (error: CancellationException) {
            throw error
        } catch (exception: Exception) {
            Snapshot.withMutableSnapshot {
                error = exception
                isLoading = false
            }
        } finally {
            isLoading = false
        }
    }
}

@Composable
fun <T> rememberScreenData(
    key1: Any? = Unit,
    load: suspend () -> T,
): ScreenData<T> {
    val state = rememberRetained(key1) { ScreenData<T>() }
    val loader by rememberUpdatedState(load)

    LaunchedEffect(state, state.retryAttempt) {
        state.load { loader() }
    }

    return state
}
