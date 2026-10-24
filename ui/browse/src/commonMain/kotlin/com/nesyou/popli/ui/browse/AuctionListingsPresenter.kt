package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.nesyou.popli.data.home.paging.AuctionPager
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.AuctionFilters
import com.nesyou.popli.ui.browse.components.AuctionFilterSelection
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.delay
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import kotlin.math.roundToLong

@Inject
class AuctionListingsPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val feed: AuctionFeed,
    @Assisted private val categoryId: Long?,
    private val auctionPager: AuctionPager,
) : Presenter<AuctionListingsState> {

    @Composable
    override fun present(): AuctionListingsState {
        var query by rememberRetained { mutableStateOf("") }
        var search by rememberRetained { mutableStateOf("") }
        var sort by rememberRetained { mutableStateOf(0) }
        var filters by rememberRetained { mutableStateOf(AuctionFilterSelection()) }
        LaunchedEffect(query) {
            delay(300)
            search = query.trim()
        }
        val requestFilters = AuctionFilters(
            search = search.takeIf { it.isNotEmpty() },
            minimumPriceMinor = filters.minimumPrice.takeIf { it > 0f }
                ?.let { (it * 100.0).roundToLong() },
            maximumPriceMinor = filters.maximumPrice.takeIf { it < 5000f }
                ?.let { (it * 100.0).roundToLong() },
            condition = when (filters.condition) {
                1 -> "new"
                2 -> "like_new"
                3 -> "good"
                4 -> "used"
                else -> null
            },
            endingInMinutes = filters.endingInMinutes,
            sort = when (sort) {
                1 -> "price_asc"
                2 -> "price_desc"
                else -> null
            },
        )
        val scope = rememberCoroutineScope()
        val auctions = remember(categoryId, feed, requestFilters, scope) {
            auctionPager(
                feed = feed,
                categoryId = categoryId,
                filters = requestFilters,
            ).flow.cachedIn(scope)
        }

        return AuctionListingsState(
            auctions = auctions.collectAsLazyPagingItems(),
            query = query,
            sort = sort,
            filters = filters,
        ) { event ->
            when (event) {
                is AuctionListingsEvent.QueryChanged -> query = event.query.take(255)
                is AuctionListingsEvent.SortChanged -> sort = event.sort
                is AuctionListingsEvent.FiltersChanged -> filters = event.filters
                AuctionListingsEvent.Back -> navigator.pop()
            }
        }
    }

}

@Inject
class AuctionListingsPresenterFactory(
    private val presenter: (Navigator, AuctionFeed, Long?) -> AuctionListingsPresenter,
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
