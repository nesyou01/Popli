package com.nesyou.popli.domain.favorites.repositories

import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.models.FavoritesPage

interface FavoritesRepository {
    suspend fun getFavorites(
        page: Int = 1,
        perPage: Int = 20,
        filter: FavoritesFilter = FavoritesFilter.All,
    ): FavoritesPage

    suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean)

    suspend fun setProductFavorite(productId: String, isFavorite: Boolean)
}
