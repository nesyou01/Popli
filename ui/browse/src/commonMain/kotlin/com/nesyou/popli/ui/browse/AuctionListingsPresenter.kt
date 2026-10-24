package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.nesyou.popli.data.home.paging.AuctionPager
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.slack.circuit.overlay.LocalOverlayHost
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class AuctionListingsPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val feed: AuctionFeed,
    @Assisted private val categoryId: Long?,
    private val auctionPager: AuctionPager,
) : Presenter<AuctionListingsState> {

    @Composable
    override fun present(): AuctionListingsState {
        val overlayHost = LocalOverlayHost.current
        val scope = rememberCoroutineScope()
        val auctions = remember(categoryId, feed, scope) {
            auctionPager(feed = feed, categoryId = categoryId).flow.cachedIn(scope)
        }

        return AuctionListingsState(
            auctions = auctions.collectAsLazyPagingItems(),
        ) { event ->
            when (event) {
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
