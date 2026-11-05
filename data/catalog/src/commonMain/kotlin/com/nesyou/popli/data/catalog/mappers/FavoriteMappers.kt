package com.nesyou.popli.data.catalog.mappers

import com.nesyou.popli.data.catalog.responses.FavoriteAuctionResponse
import com.nesyou.popli.data.catalog.responses.FavoriteOfferResponse
import com.nesyou.popli.data.catalog.responses.FavoriteResponse
import com.nesyou.popli.data.catalog.responses.FavoritesResponse
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.domain.favorites.models.FavoriteAuction
import com.nesyou.popli.domain.favorites.models.FavoriteCounts
import com.nesyou.popli.domain.favorites.models.FavoriteOffer
import com.nesyou.popli.domain.favorites.models.FavoriteType
import com.nesyou.popli.domain.favorites.models.FavoritesPage
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.sell.models.SellingMethod

internal fun FavoritesResponse.toDomain(): FavoritesPage = FavoritesPage(
    page = Page(
        data = ImmutableList(data.map { it.toDomain() }),
        currentPage = meta.currentPage,
        lastPage = meta.lastPage,
        perPage = meta.perPage,
        total = meta.total,
    ),
    counts = FavoriteCounts(
        all = meta.counts.all,
        auctions = meta.counts.auctions,
        products = meta.counts.products,
    ),
)

internal fun FavoriteResponse.toDomain(): Favorite = Favorite(
    id = id,
    type = when (type) {
        "auction" -> FavoriteType.Auction
        "product" -> FavoriteType.Product
        else -> error("Unknown favorite type: $type")
    },
    productId = productId,
    sellingMethod = when (sellingMethod) {
        "auction" -> SellingMethod.Auction
        "fixed_price" -> SellingMethod.FixedPrice
        else -> error("Unknown selling method: $sellingMethod")
    },
    savedAt = savedAt,
    title = title,
    imageUrl = imageUrl,
    condition = ProductCondition.entries.first { it.value == condition },
    conditionLabel = conditionLabel,
    attributes = attributes.toMap(),
    isFavorited = isFavorited,
    priceMinor = priceMinor,
    currency = currency,
    canView = canView,
    isEndingSoon = isEndingSoon,
    auction = auction?.toDomain(),
    offer = offer?.toDomain(),
    seller = seller.toDomain(),
)

internal fun FavoriteAuctionResponse.toDomain(): FavoriteAuction = FavoriteAuction(
    id = id,
    status = status,
    startsAt = startsAt,
    endsAt = endsAt,
    currentBidMinor = currentBidMinor,
    bidCount = bidCount,
    myBidMinor = myBidMinor,
    bidStatus = bidStatus,
    canBid = canBid,
)

internal fun FavoriteOfferResponse.toDomain(): FavoriteOffer = FavoriteOffer(
    id = id,
    isActive = isActive,
    availableQuantity = availableQuantity,
    isInStock = isInStock,
    canPurchase = canPurchase,
    variants = ImmutableList(variants.map { it.toDomain() }),
)
