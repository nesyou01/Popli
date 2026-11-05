package com.nesyou.popli.domain.favorites.models

import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.domain.user.models.PublicUser

data class Favorite(
    val id: Long,
    val type: FavoriteType,
    val productId: Long,
    val sellingMethod: SellingMethod,
    val savedAt: String?,
    val title: String,
    val imageUrl: String?,
    val condition: ProductCondition,
    val conditionLabel: String,
    val attributes: Map<String, String>,
    val isFavorited: Boolean,
    val priceMinor: Long?,
    val currency: String?,
    val canView: Boolean,
    val isEndingSoon: Boolean,
    val auction: FavoriteAuction?,
    val offer: FavoriteOffer?,
    val seller: PublicUser,
)
