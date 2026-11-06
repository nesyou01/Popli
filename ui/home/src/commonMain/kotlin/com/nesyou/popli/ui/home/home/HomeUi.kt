package com.nesyou.popli.ui.home.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.for_you
import com.nesyou.popli.ui.common.components.CategoryStrip
import com.nesyou.popli.ui.common.components.DiscoveryHero
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.common.components.ProductCard
import com.nesyou.popli.ui.common.components.fullWidthItem
import com.nesyou.popli.ui.home.components.AuctionGrid
import com.nesyou.popli.ui.home.components.AuctionSectionSkeleton
import com.nesyou.popli.ui.home.components.CategorySkeleton
import com.nesyou.popli.ui.home.components.EndingSoonSection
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

            fullWidthItem(key = "discoveryHero") {
                DiscoveryHero()
            }


            if (data == null && !state.hasHomeError) {
                fullWidthItem(key = "loadingAuctions") { AuctionSectionSkeleton(endingSoon = false) }
                fullWidthItem(key = "loadingEndingSoon") { AuctionSectionSkeleton(endingSoon = true) }
            } else if (data == null && state.hasHomeError) {
                fullWidthItem(key = "homeError") {
                    ErrorState(onRetry = { state.eventSink(HomeEvent.Retry) })
                }
            } else if (data != null) {
                if (data.auctionsForYou.isNotEmpty()) {
                    fullWidthItem(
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
                    fullWidthItem(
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
            if (feed.itemCount > 0) {
                fullWidthItem(key = "feedHeading") {
                    Heading(
                        title = stringResource(Res.string.for_you),
                        onSeeAllClicked = null,
                    )
                }
            }
            state.feedError?.let { message ->
                fullWidthItem(key = "feedActionError") {
                    Text(message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }

            items(count = feed.itemCount, key = feed.itemKey { it.id }, contentType = { "feedProduct" }) { index ->
                feed[index]?.let { product ->
                    ProductCard(
                        product = product.copy(isFavorited = state.favorites[product.productId] ?: product.isFavorited),
                        onClick = { state.eventSink(HomeEvent.OpenProduct(product)) },
                        onFavoriteChange = { state.eventSink(HomeEvent.FavoriteChanged(product, it)) },
                        modifier = Modifier.fillMaxWidth().padding(
                            start = if (index % 2 == 0) 16.dp else 0.dp,
                            end = if (index % 2 == 1) 16.dp else 0.dp,
                        ),
                    )
                }
            }
            val refresh = feed.loadState.refresh
            val append = feed.loadState.append
            if (refresh is LoadState.Loading || append is LoadState.Loading) {
                fullWidthItem(key = "feedLoading") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            if (refresh is LoadState.Error || append is LoadState.Error) {
                fullWidthItem(key = "feedError") {
                    ErrorState(onRetry = feed::retry)
                }
            }
        }
    }
}
