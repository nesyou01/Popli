package com.nesyou.popli.ui.profile.saved

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Immutable
data class SavedItem(
    val id: Int,
    val name: String,
    val detail: String,
    val condition: String,
    val image: String,
    val price: String,
    val bid: String = "",
    val endsIn: String = "",
    val status: Int = 0,
    val inCart: Boolean = false,
) {
    val isAuction: Boolean get() = endsIn.isNotEmpty()
}

@Stable
data class SavedItemsState(
    val items: List<SavedItem>,
    val filter: Int,
    val showDemo: Boolean,
    val eventSink: (SavedItemsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface SavedItemsEvent : CircuitUiEvent {
    data object Back : SavedItemsEvent
    data class Filter(val value: Int) : SavedItemsEvent
    data class Remove(val id: Int) : SavedItemsEvent
    data class Action(val id: Int) : SavedItemsEvent
}

fun savedItemsSamples(): List<SavedItem> = listOf(
    SavedItem(1, "Nike Dunk Low", "University Blue", "Size 42  ·  New", "https://images.stockx.com/images/Nike-Dunk-Low-Retro-University-Blue-Product.jpg", "780 MAD", "780 MAD", "12:45", 0),
    SavedItem(2, "Jordan 4 Retro", "Black White", "Size 42  ·  New", "https://images.stockx.com/images/Air-Jordan-4-Retro-White-Thunder-Product.jpg", "540 MAD", "520 MAD", "28:17", 1),
    SavedItem(3, "Yeezy Boost 350", "Sesame", "Size 43  ·  Used (Like new)", "https://images.stockx.com/images/adidas-Yeezy-Boost-350-V2-Sesame-Product.jpg", "620 MAD", "620 MAD", "03:12", 2),
    SavedItem(4, "Jordan 1 Retro High", "Chicago", "Size 42  ·  New", "https://images.stockx.com/images/Air-Jordan-1-Retro-High-OG-Chicago-Reimagined-Product.jpg", "1,020 MAD", "890 MAD", "2h 15m", 3),
    SavedItem(5, "Apple Watch Series 9", "GPS, 45mm, Midnight", "New", "https://store.storeimages.cdn-apple.com/1/as-images.apple.com/is/refurb-45-nc-alum-midnight-sport-band-midnight-s9?wid=600&hei=600&fmt=jpeg&qlt=85", "4,490 MAD"),
)
