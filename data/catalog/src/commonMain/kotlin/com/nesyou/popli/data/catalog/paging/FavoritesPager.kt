package com.nesyou.popli.data.catalog.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.domain.favorites.models.FavoriteCounts
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import me.tatarka.inject.annotations.Inject

@Inject
class FavoritesPager(
    private val repository: FavoritesRepository,
) {

    operator fun invoke(
        filter: FavoritesFilter = FavoritesFilter.All,
        onCountsChanged: (FavoriteCounts) -> Unit = {},
    ): Pager<Int, Favorite> =
        pagePager { page, perPage ->
            repository.getFavorites(
                page = page,
                perPage = perPage,
                filter = filter,
            ).also { onCountsChanged(it.counts) }.page
        }

}
