package com.nesyou.popli.ui.profile.bids

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.user.paging.MyBidsPager
import com.nesyou.popli.domain.user.models.BidCounts
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class MyBidsPresenter(
    @Assisted private val navigator: Navigator,
    private val myBidsPager: MyBidsPager,
) : Presenter<MyBidsState> {
    @Composable
    override fun present(): MyBidsState {
        var filter by remember { mutableStateOf(BidsFilter.All) }
        var counts by remember { mutableStateOf(BidCounts(all = 0, active = 0, ended = 0)) }
        val items = key(filter) {
            val pagingScope = rememberCoroutineScope()
            remember {
                myBidsPager(
                    filter = filter,
                    onCountsChanged = { counts = it },
                ).flow.cachedIn(pagingScope)
            }
        }
        return MyBidsState(
            items = items,
            filter = filter,
            counts = counts,
        ) { event ->
            when (event) {
                MyBidsEvent.Back -> navigator.pop()
                is MyBidsEvent.Filter -> filter = event.value
                is MyBidsEvent.Action -> navigator.goTo(AuctionDetailsScreen(auctionId = event.item.id.toString()))
            }
        }
    }
}

@Inject
class MyBidsPresenterFactory(private val presenter: (Navigator) -> MyBidsPresenter) :
    Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is MyBidsScreen) presenter(navigator) else null
}
