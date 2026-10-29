package com.nesyou.popli.ui.browse.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.retry
import com.nesyou.popli.ui.browse.components.AuctionBiddingActivitySection
import com.nesyou.popli.ui.browse.components.AuctionBottomBidBar
import com.nesyou.popli.ui.browse.components.AuctionDescriptionSection
import com.nesyou.popli.ui.browse.components.AuctionDetailsLoadingSkeleton
import com.nesyou.popli.ui.browse.components.AuctionItemDetailsSection
import com.nesyou.popli.ui.browse.components.AuctionQuestionsSection
import com.nesyou.popli.ui.browse.components.AuctionSellerSection
import com.nesyou.popli.ui.browse.components.AuctionSummarySection
import com.nesyou.popli.ui.browse.components.DetailGallery
import com.nesyou.popli.ui.browse.components.DetailToolbar
import com.nesyou.popli.ui.common.components.remainingTime
import com.nesyou.popli.ui.core.utils.NoWindowInsets
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class AuctionDetailsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        when (screen) {
            is AuctionDetailsScreen ->
                ui<AuctionDetailsState> { state, modifier ->
                    AuctionDetailsUi(state = state, modifier = modifier)
                }

            else -> null
        }
}

@Composable
private fun AuctionDetailsUi(state: AuctionDetailsState, modifier: Modifier) {
    var selectedPhoto by rememberSaveable { mutableStateOf(0) }
    val auction = state.auction
    val time = remainingTime(endsAt = auction?.endsAt.orEmpty())
    val listState = rememberLazyListState()
    val showHeader by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val showBottomBid by remember { derivedStateOf { listState.firstVisibleItemIndex > 1 } }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Scaffold(
            contentWindowInsets = NoWindowInsets,
            bottomBar = {
                if (showBottomBid && auction != null) {
                    AuctionBottomBidBar(
                        favorite = auction.isFavorited,
                        favoriteEnabled = !state.isUpdatingFavorite,
                        onPlaceBid = {},
                        onFavorite = { state.eventSink(AuctionDetailsEvent.ToggleFavorite) },
                    )
                }
            },
        ) { padding ->
            if (auction == null) {
                if (state.isLoading) {
                    AuctionDetailsLoadingSkeleton(modifier = Modifier.padding(padding))
                    return@Scaffold
                }

                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    state.error?.let {
                        Text(text = it)
                        TextButton(onClick = { state.eventSink(AuctionDetailsEvent.Retry) }) {
                            Text(text = stringResource(Res.string.retry))
                        }
                    }
                }
                return@Scaffold
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                if (state.error != null) {
                    item(key = "error") {
                        Text(text = state.error, modifier = Modifier.padding(20.dp))
                    }
                }
                item(key = "gallery") {
                    Column {
                        DetailGallery(
                            photos = auction.images.sortedBy { it.sortOrder }.map { it.url }
                                .ifEmpty { listOfNotNull(auction.imageUrl) },
                            selected = selectedPhoto,
                            onSelected = { selectedPhoto = it }
                        )
                    }
                }

                item(key = "summary") {
                    AuctionSummarySection(
                        auction = auction,
                        time = time ?: "",
                        onPlaceBid = {},
                    )
                }

                item(key = "seller") {
                    AuctionSellerSection(seller = auction.seller)
                }

                if (auction.itemDetails.isNotEmpty()) {
                    item(key = "itemDetails") {
                        AuctionItemDetailsSection(details = auction.itemDetails)
                    }
                }

                item(key = "description") {
                    AuctionDescriptionSection(description = auction.description)
                }

                item(key = "bids") {
                    AuctionBiddingActivitySection(
                        auction = auction,
                    )
                }

                item(key = "questions") {
                    AuctionQuestionsSection(state = state)
                }
            }
        }

        DetailToolbar(
            title = auction?.title.orEmpty(),
            collapsed = showHeader,
            favorite = auction?.isFavorited == true,
            favoriteEnabled = auction != null && !state.isUpdatingFavorite,
            onBack = { state.eventSink(AuctionDetailsEvent.Back) },
            onShare = {},
            onFavorite = { state.eventSink(AuctionDetailsEvent.ToggleFavorite) },
        )
    }
}
