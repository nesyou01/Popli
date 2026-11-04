package com.nesyou.popli.ui.home.sell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_check_circle
import com.nesyou.popli.resources.invalid_listing
import com.nesyou.popli.resources.listing_published
import com.nesyou.popli.resources.photo_upload_error
import com.nesyou.popli.resources.publish_failed
import com.nesyou.popli.resources.published_hint
import com.nesyou.popli.ui.common.media.rememberImagePicker
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.home.components.SellBottomBar
import com.nesyou.popli.ui.home.components.SellDeliveryDetails
import com.nesyou.popli.ui.home.components.SellHeading
import com.nesyou.popli.ui.home.components.SellItemDetails
import com.nesyou.popli.ui.home.components.SellPriceDetails
import com.nesyou.popli.ui.home.components.SellReviewDetails
import com.nesyou.popli.ui.home.components.SellSellingMethod
import com.nesyou.popli.ui.home.components.SellTopBar
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class SellUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        when (screen) {
            is SellScreen ->
                ui<SellState> { state, modifier -> SellRoute(state = state, modifier = modifier) }

            else -> null
        }
}

@Composable
fun SellUi(
    state: SellState,
    modifier: Modifier = Modifier,
    onAddPhoto: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = { SellTopBar(state = state) },
        bottomBar = { SellBottomBar(state = state) },
    ) { padding ->
        AnimatedContent(
            targetState = state.step,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(animationSpec = tween(240)) { direction * it / 10 } +
                        fadeIn(animationSpec = tween(200))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(200)) { -direction * it / 10 } +
                                fadeOut(animationSpec = tween(150)))
            },
            label = "sellStep",
        ) { step ->
            val stepState = state.copy(step = step)

            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(SCREEN_CONTENT_PADDING),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                state.error?.let { error ->
                    Text(
                        text = state.serverMessage ?: stringResource(
                            when (error) {
                                SellError.InvalidDraft -> Res.string.invalid_listing
                                SellError.Media -> Res.string.photo_upload_error
                                SellError.Publish -> Res.string.publish_failed
                            }
                        ),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (step in 4..5 && state.validation.hasErrors(step) && !state.isPublishing) {
                    Text(
                        text = stringResource(Res.string.invalid_listing),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                when (step) {
                    1 -> SellItemDetails(state = stepState, onAddPhoto = onAddPhoto)
                    2 -> SellSellingMethod(state = stepState)
                    3 -> SellDeliveryDetails(state = stepState)
                    4 -> SellPriceDetails(state = stepState)
                    5 -> SellReviewDetails(state = stepState)
                    else ->
                        SellHeading(
                            icon = Res.drawable.ic_check_circle,
                            title = Res.string.listing_published,
                            subtitle = Res.string.published_hint,
                        )
                }
            }
        }
    }
}

@Composable
private fun SellRoute(state: SellState, modifier: Modifier = Modifier) {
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
