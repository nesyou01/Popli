package com.nesyou.popli.ui.home.cart

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.CartScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class CartPresenter(
    @Assisted private val navigator: Navigator,
) : Presenter<CartState> {
    @Composable
    override fun present(): CartState {
        var items by retain { mutableStateOf(sampleCartItems()) }
        return CartState(items = items) { event ->
            when (event) {
                CartEvent.Back -> navigator.pop()
                is CartEvent.Remove -> items = items.filterNot { it.id == event.id }
                is CartEvent.Increase -> items = items.map {
                    if (it.id == event.id) it.copy(quantity = (it.quantity + 1).coerceAtMost(99)) else it
                }

                is CartEvent.Decrease -> items = items.map {
                    if (it.id == event.id) it.copy(quantity = (it.quantity - 1).coerceAtLeast(1)) else it
                }
            }
        }
    }
}

@Inject
class CartPresenterFactory(
    private val presenter: (Navigator) -> CartPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext,
    ): Presenter<*>? = if (screen is CartScreen) presenter(navigator) else null
}
