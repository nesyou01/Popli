package com.nesyou.popli.ui.explore.components

import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.ImmutableList

internal val exploreCategories = ImmutableList(
    listOf("Live", "Sneakers", "Fashion", "Collectibles", "Electronics", "Beauty", "Vintage", "Watches", "Home & Living")
        .mapIndexed { index, name ->
            Category(id = index.toLong(), name = name, slug = name.lowercase(), icon = listOf("radio", "shoe", "shirt", "card", "phone", "bottle", "clock", "clock", "grid")[index])
        }
)

internal val exploreSellers = listOf("sneakerz", "luxe.finds", "techvault", "vintage.ma", "collectibles.morocco", "camera.store")
    .mapIndexed { index, name -> Seller(id = index.toLong(), username = name, avatarUrl = "https://i.pravatar.cc/150?img=${index + 11}") }

internal data class ExploreListing(val auction: Auction, val categoryId: Long)

internal val exploreListings = listOf(
    Triple("Jordan 4 Retro", 54000L, "photo-1542291026-7eec264c27ff"),
    Triple("Sony A7 III", 180000L, "photo-1516035069371-29a1b244cc32"),
    Triple("Louis Vuitton Wallet", 42000L, "photo-1584917865442-de89df76afd3"),
    Triple("AirPods Pro", 62000L, "photo-1606220945770-b5b6c2c55bf1"),
    Triple("Charizard Card", 115000L, "photo-1606503153255-59d8b8b9b094"),
    Triple("Casio G-Shock", 32000L, "photo-1524805444758-089113d48a6d"),
).mapIndexed { index, (title, price, photo) ->
    ExploreListing(
        auction = Auction(
            id = index.toLong(), title = title,
            imageUrl = "https://images.unsplash.com/$photo?w=500&q=85",
            currentBidMinor = price, currency = "MAD", bidCount = listOf(8L, 24L, 9L, 18L, 36L, 14L)[index],
            endsAt = listOf("04:27", "07:36", "09:12", "16:03", "28:17", "04:32")[index],
            isFavorited = false, seller = exploreSellers[listOf(0, 5, 1, 2, 4, 3)[index]],
        ),
        categoryId = listOf(1L, 4L, 2L, 4L, 3L, 7L)[index],
    )
}
