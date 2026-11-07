package com.nesyou.popli.ui.profile.bids

import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.domain.favorites.models.FavoriteAuction
import com.nesyou.popli.domain.favorites.models.FavoriteType
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.domain.user.models.PublicUser
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

internal fun sampleBids(): List<Favorite> {
    val now = Clock.System.now()
    val titles = listOf("Air Jordan 4 Retro White Thunder", "Sony WH-1000XM5", "Apple Watch Series 9", "New Balance 550")
    val statuses = listOf("winning", "outbid", "won", "lost")
    val prices = listOf(185000L, 210000L, 285000L, 120000L)
    val bids = listOf(185000L, 195000L, 285000L, 110000L)
    val images = listOf(
        "https://images.stockx.com/images/Air-Jordan-4-Retro-White-Thunder-Product.jpg",
        "https://images.stockx.com/images/Sony-WH-1000XM5-Wireless-Noise-Canceling-Headphones-Black.jpg",
        "https://images.stockx.com/images/Apple-Watch-Series-9-GPS-45mm-Midnight-Aluminum-Case-with-Midnight-Sport-Band-M-L.jpg",
        "https://images.stockx.com/images/New-Balance-550-White-Green-Product.jpg",
    )
    return titles.mapIndexed { index, title ->
        val active = index < 2
        Favorite(
            id = index.toLong() + 1,
            type = FavoriteType.Auction,
            productId = index.toLong() + 1,
            sellingMethod = SellingMethod.Auction,
            savedAt = null,
            title = title,
            imageUrl = images[index],
            condition = ProductCondition.New,
            conditionLabel = "New",
            attributes = mapOf("variant" to listOf("EU 42 · Black / White", "Black", "45 mm · Midnight", "EU 43 · White / Green")[index]),
            isFavorited = false,
            priceMinor = prices[index],
            currency = "MAD",
            canView = true,
            isEndingSoon = index == 1,
            auction = FavoriteAuction(
                id = index.toLong() + 1,
                status = if (active) "active" else "sold",
                startsAt = null,
                endsAt = (now + (if (active) index + 1 else -1).hours).toString(),
                currentBidMinor = prices[index],
                bidCount = 12L + index,
                myBidMinor = bids[index],
                bidStatus = statuses[index],
                canBid = active,
            ),
            offer = null,
            seller = PublicUser(id = 1, name = "Demo seller"),
        )
    }
}
