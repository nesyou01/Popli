package com.nesyou.popli.ui.browse.product

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.ProductDetailsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class ProductDetailsPresenter(
    @Assisted private val navigator: Navigator,
) : Presenter<ProductDetailsState> {
    @Composable
    override fun present(): ProductDetailsState {
        var size by rememberSaveable { mutableStateOf(42) }
        var quantity by rememberSaveable { mutableStateOf(1) }
        var favorite by rememberSaveable { mutableStateOf(false) }
        return ProductDetailsState(
            selectedSize = size,
            quantity = quantity,
            favorite = favorite,
        ) { event ->
            when (event) {
                ProductDetailsEvent.Back -> navigator.pop()
                ProductDetailsEvent.ToggleFavorite -> favorite = !favorite
                is ProductDetailsEvent.SelectSize -> if (event.size in 40..45) size = event.size
                is ProductDetailsEvent.ChangeQuantity -> quantity = event.quantity.coerceIn(1, 3)
            }
        }
    }
}

@Inject
class ProductDetailsPresenterFactory(
    private val presenter: (Navigator) -> ProductDetailsPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is ProductDetailsScreen) presenter(navigator) else null
}
