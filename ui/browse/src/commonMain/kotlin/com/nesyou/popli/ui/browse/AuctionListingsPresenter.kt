package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.nesyou.popli.data.home.paging.AuctionPager
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.domain.home.models.AuctionSort
import com.nesyou.popli.ui.browse.components.AuctionFilterSelection
import com.nesyou.popli.ui.browse.overlays.AuctionFiltersOverlay
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.slack.circuit.overlay.LocalOverlayHost
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.internal.rememberStableCoroutineScope
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import kotlin.math.roundToLong

@Inject
class AuctionListingsPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val feed: AuctionFeed,
    @Assisted private val categoryId: String?,
    private val auctionPager: AuctionPager,
) : Presenter<AuctionListingsState> {

    @Composable
    override fun present(): AuctionListingsState {
        val overlayHost = LocalOverlayHost.current
        var query by remember { mutableStateOf("") }
        var sort by remember { mutableStateOf<AuctionSort?>(null) }
        var filters by remember { mutableStateOf(AuctionFilterSelection()) }
        val scope = rememberStableCoroutineScope()
        val auctions = remember(scope) {
            auctionPager(
                feed = feed,
                categoryId = categoryId,
                filters = buildAuctionFiltersRequest(
                    search = query,
                    filters = filters,
                    sort = sort,
                ),
            ).flow.cachedIn(scope)
        }


        return AuctionListingsState(
            auctions = auctions.collectAsLazyPagingItems(),
            query = query,
            sort = sort,
            activeFilters = filters.activeCount
        ) { event ->
            when (event) {
                is AuctionListingsEvent.QueryChanged -> query = event.query.take(255)
                is AuctionListingsEvent.SortChanged -> sort = event.sort
                is AuctionListingsEvent.FiltersChanged -> filters = event.filters
                is AuctionListingsEvent.OpenAuction -> navigator.goTo(com.nesyou.popli.ui.navigation.AuctionDetailsScreen(auctionId = event.id.toString()))
                AuctionListingsEvent.Back -> navigator.pop()
                AuctionListingsEvent.ShowFilters ->
                    scope.launch {
                        overlayHost.show(AuctionFiltersOverlay(filters))
                    }
            }
        }
    }

    private fun buildAuctionFiltersRequest(
        search: String,
        filters: AuctionFilterSelection,
        sort: AuctionSort?
    ): AuctionFilters =
        AuctionFilters(
            search = search.trim().takeIf { it.isNotEmpty() },
            minimumPriceMinor = filters.minimumPrice.takeIf { it > 0f }
                ?.let { (it * 100.0).roundToLong() },
            maximumPriceMinor = filters.maximumPrice.takeIf { it < 5000f }
                ?.let { (it * 100.0).roundToLong() },
            condition = filters.condition,
            endingInMinutes = filters.endingInMinutes,
            sort = sort,
        )
}

@Inject
class AuctionListingsPresenterFactory(
    private val presenter: (Navigator, AuctionFeed, String?) -> AuctionListingsPresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        when (screen) {
            is AuctionListingsScreen -> presenter(navigator, screen.feed, screen.categoryId)
            else -> null
        }
}
