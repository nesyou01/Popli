package com.nesyou.popli.ui.home.cart

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.PagingData
import com.nesyou.popli.domain.cart.models.CartAvailability
import com.nesyou.popli.domain.cart.models.CartItem
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.coroutines.flow.Flow

@Stable
class CartState(
    val items: Flow<PagingData<CartItem>>,
    val updating: Set<Long>,
    val error: String?,
    val eventSink: (CartEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface CartEvent : CircuitUiEvent {
    data object Back : CartEvent
    data object DismissError : CartEvent
    data class Increase(val item: CartItem) : CartEvent
    data class Decrease(val item: CartItem) : CartEvent
    data class Remove(val item: CartItem) : CartEvent
}

internal val CartItem.canIncrease: Boolean
    get() = availability != CartAvailability.OfferUnavailable && quantity < minOf(availableStock, 9999)
