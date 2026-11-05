package com.nesyou.popli.ui.reels

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.load_more
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.core.components.StatusBarStyle
import com.nesyou.popli.ui.navigation.ReelsScreen
import com.nesyou.popli.ui.reels.components.ReelActions
import com.nesyou.popli.ui.reels.components.ReelBackground
import com.nesyou.popli.ui.reels.components.ReelProductCard
import com.nesyou.popli.ui.reels.components.ReelSellerDetails
import com.nesyou.popli.ui.reels.components.ReelsHeader
import com.nesyou.popli.ui.reels.components.ReelsLoadingSkeleton
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import kotlinx.coroutines.flow.distinctUntilChanged
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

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

@Suppress("DEPRECATION")
@Composable
fun ReelsUi(state: ReelsState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val pager = rememberPagerState { state.reels.size }

    LaunchedEffect(pager, state.reels.map { it.id }) {
        snapshotFlow { pager.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                state.reels.getOrNull(page)?.let { state.eventSink(ReelsEvent.Viewed(it.id)) }
            }
    }

    StatusBarStyle(darkIcons = false)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.scrim,
        contentColor = colors.surface
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.reels.isEmpty() && state.isLoading) {
                ReelsLoadingSkeleton()
            } else if (state.reels.isEmpty() && state.feedError != null) {
                ErrorState(
                    description = state.feedError,
                    onRetry = { state.eventSink(ReelsEvent.LoadMore) },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                VerticalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize(),
                    key = { state.reels[it].id }
                ) { page ->
                    val reel = state.reels[page]
                    val shareUrl = reel.videoUrl?.takeIf { it.isNotBlank() }
                        ?: reel.thumbnailUrl?.takeIf { it.isNotBlank() }

                    Box(Modifier.fillMaxSize()) {
                        ReelBackground(
                            thumbnailUrl = reel.thumbnailUrl ?: reel.listing?.imageUrl
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 25.dp),
                        ) {
                            Spacer(Modifier.height(64.dp))

                            Spacer(Modifier.weight(1f))

                            Row(
                                verticalAlignment = Alignment.Bottom
                            ) {
                                ReelSellerDetails(
                                    name = reel.seller.username?.let { "@$it" } ?: reel.seller.name,
                                    isVerified = reel.seller.isVerified,
                                    isFollowed = reel.seller.isFollowed,
                                    caption = reel.caption,
                                    hashtags = reel.hashtags,
                                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                                )

                                ReelActions(
                                    avatarUrl = reel.seller.avatarUrl,
                                    liked = reel.isLiked,
                                    likeCount = reel.likeCount,
                                    commentCount = reel.commentCount,
                                    shareCount = reel.shareCount,
                                    likeEnabled = reel.id !in state.pendingLikes,
                                    shareEnabled = shareUrl != null,
                                    onLike = { state.eventSink(ReelsEvent.ToggleLike(reel.id)) },
                                    onComments = { state.eventSink(ReelsEvent.OpenComments(reel.id)) },
                                    onShare = {
                                        state.eventSink(ReelsEvent.Share(reel.id))
                                    },
                                    onMore = {}
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            reel.listing?.let { listing ->
                                ReelProductCard(
                                    title = listing.title,
                                    imageUrl = listing.imageUrl,
                                    price = formatBid(
                                        minor = listing.currentBidMinor,
                                        currency = listing.currency
                                    ),
                                    status = listing.status,
                                )
                            }

                            if (page == state.reels.lastIndex) {
                                if (state.isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                                } else if (state.hasMore) {
                                    if (state.feedError != null) {
                                        ErrorState(
                                            description = state.feedError,
                                            onRetry = { state.eventSink(ReelsEvent.LoadMore) },
                                        )
                                    } else {
                                        TextButton(
                                            onClick = { state.eventSink(ReelsEvent.LoadMore) },
                                            modifier = Modifier.align(Alignment.CenterHorizontally),
                                        ) {
                                            Text(stringResource(Res.string.load_more))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ReelsHeader()
        }
    }
}
