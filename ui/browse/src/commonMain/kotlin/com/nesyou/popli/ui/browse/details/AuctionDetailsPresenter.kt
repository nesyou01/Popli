package com.nesyou.popli.ui.browse.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

@Inject
class AuctionDetailsPresenter(@Assisted private val navigator: Navigator) :
    Presenter<AuctionDetailsState> {
    @Composable
    override fun present(): AuctionDetailsState {
        var currentBid by rememberSaveable { mutableStateOf(540) }
        var bidCount by rememberSaveable { mutableStateOf(8) }
        var favorite by rememberSaveable { mutableStateOf(false) }
        var maxBid by rememberSaveable { mutableStateOf<Int?>(null) }
        val endsAt = rememberSaveable { (Clock.System.now() + 16038.seconds).toString() }

        return AuctionDetailsState(
            currentBid = currentBid,
            bidCount = bidCount,
            favorite = favorite,
            maxBid = maxBid,
            endsAt = endsAt,
        ) { event ->
            when (event) {
                AuctionDetailsEvent.Back -> navigator.pop()
                AuctionDetailsEvent.ToggleFavorite -> favorite = !favorite
                is AuctionDetailsEvent.PlaceBid ->
                    if (event.amount > currentBid) {
                        currentBid = event.amount
                        bidCount++
                    }

                is AuctionDetailsEvent.SetMaxBid ->
                    if (event.amount > currentBid) {
                        maxBid = event.amount
                    }
            }
        }
    }
}

@Inject
class AuctionDetailsPresenterFactory(
    private val presenter: (Navigator) -> AuctionDetailsPresenter
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext,
    ): Presenter<*>? =
        when (screen) {
            is AuctionDetailsScreen -> presenter(navigator)
            else -> null
        }
}
