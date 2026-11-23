package com.nesyou.popli.ui.home.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ending_soon
import com.nesyou.popli.resources.popular_auctions
import com.nesyou.popli.ui.common.components.CategoryStrip
import com.nesyou.popli.ui.common.components.DiscoveryHero
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.common.components.fullWidthItem
import com.nesyou.popli.ui.common.utils.rememberBannerOpener
import com.nesyou.popli.ui.home.components.AuctionSectionSkeleton
import com.nesyou.popli.ui.home.components.CategorySkeleton
import com.nesyou.popli.ui.home.components.HomeAuctionSection
import com.nesyou.popli.ui.home.components.homeFeedSection
import com.nesyou.popli.ui.navigation.HomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class HomeUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is HomeScreen -> ui<HomeState> { state, modifier -> HomeUi(state, modifier) }
        else -> null
    }
}

@Composable
fun HomeUi(state: HomeState, modifier: Modifier = Modifier) {
    val openBanner = rememberBannerOpener()
    val data = state.data
    val categories = state.categories
    val feed = state.feed.collectAsLazyPagingItems()

    Surface(
        modifier = modifier,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            if (categories == null && !state.hasCategoriesError) {
                fullWidthItem(key = "loadingCategories") { CategorySkeleton() }
            } else if (categories == null && state.hasCategoriesError && !state.hasHomeError) {
                fullWidthItem(key = "categoriesError") {
                    ErrorState(onRetry = { state.eventSink(HomeEvent.Retry) })
                }
            } else if (!categories.isNullOrEmpty()) {
                fullWidthItem(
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

            if (data != null && data.banners.isNotEmpty()) {
                fullWidthItem(
                    key = "banners",
                    contentType = "banners",
                ) {
                    DiscoveryHero(banners = data.banners, onBannerClick = openBanner)
                }
            }

            if (data == null && !state.hasHomeError) {
                fullWidthItem(key = "loadingAuctions") {
                    AuctionSectionSkeleton(endingSoon = false)
                }

                fullWidthItem(key = "loadingEndingSoon") {
                    AuctionSectionSkeleton(endingSoon = true)
                }
            } else if (data == null && state.hasHomeError) {
                fullWidthItem(key = "homeError") {
                    ErrorState(onRetry = { state.eventSink(HomeEvent.Retry) })
                }
            } else if (data != null) {
                if (data.popularAuctions.isNotEmpty()) {
                    fullWidthItem(
                        key = "popularAuctions",
                        contentType = "auctionSection",
                    ) {
                        HomeAuctionSection(
                            title = stringResource(Res.string.popular_auctions),
                            auctions = data.popularAuctions,
                            favorites = state.favorites,
                            onAuctionClick = { state.eventSink(HomeEvent.OpenProduct(it)) },
                            onFavoriteChange = { product, favorite ->
                                state.eventSink(HomeEvent.FavoriteChanged(product, favorite))
                            },
                        )
                    }
                }

                if (data.endingSoon.isNotEmpty()) {
                    fullWidthItem(
                        key = "endingSoon",
                        contentType = "auctionSection",
                    ) {
                        HomeAuctionSection(
                            title = stringResource(Res.string.ending_soon),
                            auctions = data.endingSoon,
                            favorites = state.favorites,
                            onAuctionClick = { state.eventSink(HomeEvent.OpenProduct(it)) },
                            onFavoriteChange = { product, favorite ->
                                state.eventSink(HomeEvent.FavoriteChanged(product, favorite))
                            },
                            clock = true,
                        )
                    }
                }
            }

            homeFeedSection(
                feed = feed,
                favorites = state.favorites,
                error = state.feedError,
                onProductClick = { state.eventSink(HomeEvent.OpenProduct(it)) },
                onFavoriteChange = { product, favorite ->
                    state.eventSink(HomeEvent.FavoriteChanged(product, favorite))
                },
            )
        }
    }
}
