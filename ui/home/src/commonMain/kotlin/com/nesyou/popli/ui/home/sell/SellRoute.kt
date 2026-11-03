package com.nesyou.popli.ui.home.sell

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.nesyou.popli.ui.common.media.rememberImagePicker

@Composable
internal fun SellRoute(state: SellState, modifier: Modifier = Modifier) {
    val pickImages = rememberImagePicker(
        maxItems = 10 - state.photos.size,
        onResult = { state.eventSink(SellEvent.PhotosSelected(it)) },
        onError = { state.eventSink(SellEvent.MediaFailed) },
        onLoading = { state.eventSink(SellEvent.MediaLoadingChanged(it)) },
    )
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        onBackCompleted = { state.eventSink(SellEvent.Back) },
    )
    SellUi(
        state = state, modifier = modifier,
        onAddPhoto = { if (!state.isReadingMedia && !state.isPublishing) pickImages() },
    )
}
