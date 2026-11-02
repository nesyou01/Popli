package com.nesyou.popli.ui.home.sell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class SellPresenter(@Assisted private val navigator: Navigator) : Presenter<SellState> {
    @Composable
    override fun present(): SellState {
        var state by retain { mutableStateOf(SellState(eventSink = {})) }

        return state.copy(
            eventSink = { event ->
                when (event) {
                    SellEvent.Back -> {
                        if (state.step > 1) state = state.copy(step = state.step - 1)
                        else navigator.pop()
                    }
                    SellEvent.Continue -> {
                        if (state.canContinue && state.step <= 5) {
                            state = state.copy(step = state.step + 1)
                        }
                    }
                    SellEvent.Done -> navigator.pop()
                    is SellEvent.TitleChanged -> state = state.copy(title = event.value.take(80))
                    is SellEvent.DescriptionChanged ->
                        state = state.copy(description = event.value.take(500))
                    is SellEvent.CategoryChanged -> state = state.copy(category = event.value)
                    is SellEvent.ConditionChanged -> state = state.copy(condition = event.value)
                    is SellEvent.AuctionChanged -> state = state.copy(auction = event.value)
                    is SellEvent.PriceChanged -> state = state.copy(price = event.value)
                    is SellEvent.IncrementChanged -> state = state.copy(increment = event.value)
                    is SellEvent.StartChanged -> state = state.copy(start = event.value)
                    is SellEvent.EndChanged -> state = state.copy(end = event.value)
                    SellEvent.AddPhoto -> {
                        if (state.photos.size < 10) {
                            val id = (state.photos.maxOrNull() ?: -1) + 1
                            state = state.copy(photos = state.photos.add(id))
                        }
                    }
                    is SellEvent.RemovePhoto ->
                        state = state.copy(photos = state.photos.remove(event.id))
                    is SellEvent.ShippingChanged -> state = state.copy(shipping = event.value)
                    is SellEvent.WeightChanged -> state = state.copy(weight = event.value)
                    is SellEvent.DimensionsChanged -> state = state.copy(dimensions = event.value)
                    is SellEvent.RegionChanged -> state = state.copy(region = event.value)
                }
            }
        )
    }
}

@Inject
class SellPresenterFactory(private val presenter: (Navigator) -> SellPresenter) :
    Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext,
    ): Presenter<*>? = if (screen is SellScreen) presenter(navigator) else null
}
