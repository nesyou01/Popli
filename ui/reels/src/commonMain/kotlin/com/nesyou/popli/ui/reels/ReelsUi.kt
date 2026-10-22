package com.nesyou.popli.ui.reels

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.StatusBarStyle
import com.nesyou.popli.ui.navigation.ReelsScreen
import com.nesyou.popli.ui.reels.components.ReelActions
import com.nesyou.popli.ui.reels.components.ReelBackground
import com.nesyou.popli.ui.reels.components.ReelPreviewButton
import com.nesyou.popli.ui.reels.components.ReelProductCard
import com.nesyou.popli.ui.reels.components.ReelProgress
import com.nesyou.popli.ui.reels.components.ReelSellerDetails
import com.nesyou.popli.ui.reels.components.ReelsHeader
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class ReelsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is ReelsScreen -> ui<ReelsState> { state, modifier ->
            ReelsUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }
}

@Composable
fun ReelsUi(
    state: ReelsState,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var liked by rememberSaveable { mutableStateOf(false) }
    var followed by rememberSaveable { mutableStateOf(false) }
    var previewing by rememberSaveable { mutableStateOf(false) }

    StatusBarStyle(
        darkIcons = false
    )

    Surface(
        modifier = modifier,
        color = colors.scrim,
        contentColor = colors.surface
    ) {
        Box {
            ReelBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                ReelsHeader(
                    onAction = {}
                )

                Spacer(Modifier.weight(1f))

                Row(verticalAlignment = Alignment.Bottom) {
                    ReelSellerDetails(
                        followed = followed,
                        onFollow = { followed = !followed },
                        modifier = Modifier.weight(1f)
                    )
                    ReelActions(
                        liked = liked,
                        onLike = { liked = !liked },
                        onMessage = { }
                    )
                }

                Spacer(Modifier.height(12.dp))

                ReelProductCard(onClick = {})
                ReelProgress(selectedTab = selectedTab)
            }
            ReelPreviewButton(
                previewing = previewing,
                onClick = { previewing = !previewing },
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
