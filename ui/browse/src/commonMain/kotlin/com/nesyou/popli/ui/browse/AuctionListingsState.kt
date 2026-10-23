package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Seller
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Immutable
internal data class AuctionListing(
    val id: Int,
    val title: String,
    val price: Int,
    val bids: Int,
    val seller: String,
    val time: String? = null,
    val days: Int = 2,
    val isNew: Boolean = false,
) {
    fun toAuction(imageUrl: String) = Auction(
        id = id.toLong(),
        title = title,
        imageUrl = imageUrl,
        currentBidMinor = price.toLong() * 100,
        currency = "MAD",
        bidCount = bids.toLong(),
        endsAt = time ?: "${days}d",
        isFavorited = false,
        seller = Seller(
            id = id.toLong(),
            username = seller,
            avatarUrl = "",
        ),
    )
}

internal val sampleAuctions = listOf(
    AuctionListing(1, "Jordan 4 Retro", 540, 8, "sneakerz", "04:27"),
    AuctionListing(2, "Nike Dunk Low", 780, 22, "sneaker.dz", "12:45"),
    AuctionListing(3, "Yeezy Boost 350", 620, 8, "kicks.ma", "16:03", isNew = true),
    AuctionListing(4, "New Balance 550", 450, 12, "vintage.ma"),
    AuctionListing(5, "Jordan 1 Retro High", 980, 18, "sneakervault", days = 3),
    AuctionListing(6, "Jordan 3 Retro", 1200, 25, "retro.collects", days = 4),
    AuctionListing(7, "Nike Dunk Low", 680, 16, "sneaker.dz"),
    AuctionListing(8, "Yeezy 350 V2", 850, 14, "kicks.ma", days = 3),
)

@Stable
class AuctionListingsState(
    val category: String,
    val eventSink: (AuctionListingsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface AuctionListingsEvent : CircuitUiEvent {
    data object Back : AuctionListingsEvent
}
