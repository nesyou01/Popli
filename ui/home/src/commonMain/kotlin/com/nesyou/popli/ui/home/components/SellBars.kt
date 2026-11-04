package com.nesyou.popli.ui.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.continue_
import com.nesyou.popli.resources.done
import com.nesyou.popli.resources.publish_auction
import com.nesyou.popli.resources.publish_listing
import com.nesyou.popli.resources.publishing
import com.nesyou.popli.resources.reading_photos
import com.nesyou.popli.resources.sell_item
import com.nesyou.popli.resources.step_progress
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellTopBar(state: SellState) {
    val progress by
        animateFloatAsState(
            targetValue = state.step.coerceAtMost(5) / 5f,
            animationSpec = tween(durationMillis = 300),
            label = "sellProgress",
        )
    Column {
        CenterAlignedTopAppBar(
            title = { Text(stringResource(Res.string.sell_item)) },
            navigationIcon = { BackIconButton(onClick = { state.eventSink(SellEvent.Back) }) },
        )

        if (state.step <= 5)
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.weight(1f).height(7.dp),
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                )
                Text(
                    text = stringResource(Res.string.step_progress, state.step),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
    }
}

@Composable
internal fun SellBottomBar(state: SellState) {
    Surface {
        Column(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
            AppButton(
                onClick = {
                    state.eventSink(if (state.step == 6) SellEvent.Done else SellEvent.Continue)
                },
                enabled = !state.isPublishing && !state.isReadingMedia,
            ) {
                if (state.isPublishing || state.isReadingMedia) {
                    CircularProgressIndicator(modifier = Modifier.height(24.dp))
                }
                Text(
                    text =
                        stringResource(
                            when {
                                state.isPublishing -> Res.string.publishing
                                state.isReadingMedia -> Res.string.reading_photos
                                state.step == 6 -> Res.string.done
                                state.step == 5 && state.sellingMethod == SellingMethod.Auction -> Res.string.publish_auction
                                state.step == 5 -> Res.string.publish_listing
                                else -> Res.string.continue_
                            }
                        )
                )
            }
        }
    }
}
