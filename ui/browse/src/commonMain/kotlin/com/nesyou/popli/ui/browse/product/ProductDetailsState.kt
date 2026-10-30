package com.nesyou.popli.ui.browse.product

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ProductDetailsState(
    val selectedSize: Int = 42,
    val quantity: Int = 1,
    val favorite: Boolean = false,
    val eventSink: (ProductDetailsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ProductDetailsEvent : CircuitUiEvent {
    data object Back : ProductDetailsEvent
    data object ToggleFavorite : ProductDetailsEvent
    data class SelectSize(val size: Int) : ProductDetailsEvent
    data class ChangeQuantity(val quantity: Int) : ProductDetailsEvent
}
