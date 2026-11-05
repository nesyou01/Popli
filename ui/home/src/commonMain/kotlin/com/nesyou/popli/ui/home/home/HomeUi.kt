package com.nesyou.popli.ui.home.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.ui.common.components.CategoryStrip
import com.nesyou.popli.ui.common.components.DiscoveryHero
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.home.components.AuctionGrid
import com.nesyou.popli.ui.home.components.EndingSoonSection
import com.nesyou.popli.ui.home.components.homeCategoriesLoadingSkeleton
import com.nesyou.popli.ui.home.components.homeLoadingSkeleton
import com.nesyou.popli.ui.navigation.HomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class HomeUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is HomeScreen -> ui<HomeState> { state, modifier -> HomeUi(state, modifier) }
        else -> null
    }
}

@Composable
fun HomeUi(state: HomeState, modifier: Modifier = Modifier) {
    val data = state.data
    val categories = state.categories

    Surface(
        modifier = modifier,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            if (categories == null && !state.hasCategoriesError) {
                homeCategoriesLoadingSkeleton()
            } else if (categories == null && state.hasCategoriesError && !state.hasHomeError) {
                item(key = "categoriesError") {
                    ErrorState(onRetry = { state.eventSink(HomeEvent.Retry) })
                }
            } else if (!categories.isNullOrEmpty()) {
                item(
                    key = "categories",
                    contentType = "categories"
                ) {
                    CategoryStrip(
                        categories = categories,
                        selectedCategoryId = state.selectedCategoryId,
                        onCategorySelected = { state.eventSink(HomeEvent.CategorySelected(it)) }
                    )
                }
            }

            item(key = "discoveryHero") {
                DiscoveryHero()
            }


            if (data == null && !state.hasHomeError) {
                homeLoadingSkeleton()
            } else if (data == null && state.hasHomeError) {
                item(key = "homeError") {
                    ErrorState(onRetry = { state.eventSink(HomeEvent.Retry) })
                }
            } else if (data != null) {
                if (data.auctionsForYou.isNotEmpty()) {
                    item(
                        key = AuctionFeed.ForYou,
                        contentType = "AuctionGrid"
                    ) {
                        AuctionGrid(
                            onAuctionClick = { state.eventSink(HomeEvent.OpenAuction(it)) },
                            auctions = data.auctionsForYou,
                            onSeeAllClicked = {
                                state.eventSink(
                                    HomeEvent.SeeAllAuctions(
                                        AuctionFeed.ForYou,
                                        it
                                    )
                                )
                            }
                        )
                    }
                }

                if (data.endingSoon.isNotEmpty()) {
                    item(
                        key = AuctionFeed.EndingSoon,
                        contentType = "EndingSoonSection"
                    ) {
                        EndingSoonSection(
                            onAuctionClick = { state.eventSink(HomeEvent.OpenAuction(it)) },
                            auctions = data.endingSoon,
                            onSeeAllClicked = {
                                state.eventSink(
                                    HomeEvent.SeeAllAuctions(
                                        AuctionFeed.EndingSoon,
                                        it
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
