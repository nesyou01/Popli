package com.nesyou.popli.ui.profile.profile

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Immutable
data class ProfileListing(
    val id: Int,
    val name: String,
    val price: String,
    val image: String,
    val views: Int,
    val likes: Int,
    val bids: Int,
    val sold: Boolean = false,
)

@Stable
data class ProfileState(
    val selectedTab: Int = 0,
    val favorites: Set<Int> = emptySet(),
    val listings: List<ProfileListing> = demoListings,
    val eventSink: (ProfileEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ProfileEvent : CircuitUiEvent {
    data class SelectTab(val index: Int) : ProfileEvent

    data class ToggleFavorite(val id: Int) : ProfileEvent

}

private val demoListings = listOf(
    ProfileListing(1, "Jordan 4 Retro", "540", "https://images.unsplash.com/photo-1600185365926-3a2ce3cdb9eb?w=500", 248, 32, 8),
    ProfileListing(2, "Sony A7 III", "1,800", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=500", 320, 54, 12),
    ProfileListing(3, "Louis Vuitton Wallet", "420", "https://images.unsplash.com/photo-1584917865442-de89df76afd3?w=500", 190, 28, 9),
    ProfileListing(4, "AirPods Pro", "620", "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?w=500", 412, 46, 18, true),
    ProfileListing(5, "Nike Dunk Low", "780", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500", 276, 39, 11),
    ProfileListing(6, "Casio G-Shock", "320", "https://images.unsplash.com/photo-1524805444758-089113d48a6d?w=500", 318, 27, 14, true),
)
