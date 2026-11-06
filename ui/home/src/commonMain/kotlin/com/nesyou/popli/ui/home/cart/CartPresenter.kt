package com.nesyou.popli.ui.home.cart


import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.catalog.constants.CartConstants.MAX_CART_ITEMS
import com.nesyou.popli.data.catalog.paging.CartItemsPager
import com.nesyou.popli.domain.cart.models.CartItem
import com.nesyou.popli.domain.cart.repositories.CartRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.CartScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class CartPresenter(
    @Assisted private val navigator: Navigator,
    private val cartItemsPager: CartItemsPager,
    private val repository: CartRepository,
) : Presenter<CartState> {
    @Composable
    override fun present(): CartState {
        var updating by remember { mutableStateOf(emptySet<Long>()) }
        var error by remember { mutableStateOf<String?>(null) }
        var generation by remember { mutableIntStateOf(0) }
        val scope = rememberCoroutineScope()
        val items =
            remember(generation) {
                cartItemsPager(pageSize = MAX_CART_ITEMS).flow.cachedIn(scope)
            }

        fun updateItem(item: CartItem, quantity: Int?) {
            if (item.variantId in updating) return
            updating = updating + item.variantId
            scope.launch {
                error = null
                try {
                    if (quantity == null) {
                        repository.removeItem(item.variantId)
                    } else {
                        repository.setQuantity(variantId = item.variantId, quantity = quantity)
                    }
                    generation++
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    error = exception.localizedMessage()
                } finally {
                    updating = updating - item.variantId
                }
            }
        }

        return CartState(
            items = items,
            updating = updating,
            error = error
        ) { event ->
            when (event) {
                CartEvent.Back -> navigator.pop()
                CartEvent.DismissError -> error = null
                is CartEvent.Remove -> updateItem(item = event.item, quantity = null)
                is CartEvent.Increase -> if (event.item.canIncrease) {
                    updateItem(item = event.item, quantity = event.item.quantity + 1)
                }

                is CartEvent.Decrease -> if (event.item.quantity > 1) {
                    updateItem(item = event.item, quantity = event.item.quantity - 1)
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
