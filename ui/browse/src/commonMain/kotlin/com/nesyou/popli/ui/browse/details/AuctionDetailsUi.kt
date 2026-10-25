package com.nesyou.popli.ui.browse.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.browse.components.AuctionBiddingActivitySection
import com.nesyou.popli.ui.browse.components.AuctionBottomBidBar
import com.nesyou.popli.ui.browse.components.AuctionDescriptionSection
import com.nesyou.popli.ui.browse.components.AuctionQuestionsSection
import com.nesyou.popli.ui.browse.components.AuctionSellerSection
import com.nesyou.popli.ui.browse.components.AuctionShippingSection
import com.nesyou.popli.ui.browse.components.AuctionSpecificationsSection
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
    val time = remainingTime(endsAt = state.endsAt)
    val listState = rememberLazyListState()
    val showHeader by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val showBottomBid by remember { derivedStateOf { listState.firstVisibleItemIndex > 1 } }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Scaffold(
            contentWindowInsets = NoWindowInsets,
            bottomBar = {
                if (showBottomBid) {
                    AuctionBottomBidBar(
                        favorite = state.favorite,
                        onPlaceBid = {},
                        onFavorite = { state.eventSink(AuctionDetailsEvent.ToggleFavorite) },
                    )
                }
            },
        ) { padding ->
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item(key = "gallery") {
                    Column {
                        DetailGallery(
                            selected = selectedPhoto,
                            onSelected = { selectedPhoto = it }
                        )
                    }
                }

                item(key = "summary") {
                    AuctionSummarySection(
                        currentBid = state.currentBid,
                        bidCount = state.bidCount,
                        maxBid = state.maxBid,
                        time = time,
                        onPlaceBid = {},
                        onSetMaxBid = { state.eventSink(AuctionDetailsEvent.SetMaxBid(it)) },
                    )
                }

                item(key = "seller") {
                    AuctionSellerSection(onViewProfile = {})
                }

                item(key = "specifications") {
                    AuctionSpecificationsSection()
                }

                item(key = "description") {
                    AuctionDescriptionSection()
                }

                item(key = "bids") {
                    AuctionBiddingActivitySection(
                        currentBid = state.currentBid,
                        bidCount = state.bidCount,
                    )
                }

                item(key = "shipping") {
                    AuctionShippingSection()
                }

                item(key = "questions") {
                    AuctionQuestionsSection()
                }
            }
        }

        DetailToolbar(
            collapsed = showHeader,
            favorite = state.favorite,
            onBack = { state.eventSink(AuctionDetailsEvent.Back) },
            onShare = {},
            onFavorite = { state.eventSink(AuctionDetailsEvent.ToggleFavorite) },
        )
    }
}
