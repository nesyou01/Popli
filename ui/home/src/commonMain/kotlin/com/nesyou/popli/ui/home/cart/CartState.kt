package com.nesyou.popli.ui.home.cart

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Immutable
data class CartItem(
    val id: String,
    val title: String,
    val variant: String,
    val size: String? = null,
    val price: Int,
    val imageUrl: String,
    val quantity: Int = 1,
    val isFavorite: Boolean = false,
)

@Stable
data class CartState(
    val items: List<CartItem>,
    val eventSink: (CartEvent) -> Unit,
) : CircuitUiState {
    val total: Int get() = items.sumOf { it.price * it.quantity }
    val itemCount: Int get() = items.sumOf { it.quantity }
}

@Immutable
sealed interface CartEvent : CircuitUiEvent {
    data object Back : CartEvent
    data class Increase(val id: String) : CartEvent
    data class Decrease(val id: String) : CartEvent
    data class Remove(val id: String) : CartEvent
}

internal fun sampleCartItems(): List<CartItem> = listOf(
    CartItem(
        id = "dunk",
        title = "Nike Dunk Low",
        variant = "University Blue",
        size = "42",
        price = 780,
        imageUrl = "https://images.stockx.com/images/Nike-Dunk-Low-Retro-University-Blue-Product.jpg?w=600&h=600&fit=fill&bg=FFFFFF&auto=compress&q=85",
    ),
    CartItem(
        id = "airpods",
        title = "Apple AirPods Max",
        variant = "Space Gray",
        price = 5490,
        imageUrl = "https://store.storeimages.cdn-apple.com/4982/as-images.apple.com/is/airpods-max-select-spacegray-202011?wid=600&hei=600&fmt=png-alpha&.v=1604022365000",
    ),
    CartItem(
        id = "watch",
        title = "Apple Watch Series 9",
        variant = "GPS, 45mm, Midnight",
        price = 4490,
        imageUrl = "https://www.apple.com/newsroom/images/2023/09/apple-introduces-the-advanced-new-apple-watch-series-9/article/Apple-Watch-S9-midnight-aluminum-Sport-Loop-midnight-230912_inline.jpg.large.jpg",
    ),
)

internal fun formatCartAmount(amount: Int): String =
    amount.toString().reversed().chunked(3).joinToString(",").reversed()
