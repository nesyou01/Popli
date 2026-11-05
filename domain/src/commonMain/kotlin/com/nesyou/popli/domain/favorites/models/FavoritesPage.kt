package com.nesyou.popli.domain.favorites.models

import com.nesyou.popli.domain.models.Page

data class FavoritesPage(
    val page: Page<Favorite>,
    val counts: FavoriteCounts,
)
