package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FavoritesResponse(
    @SerialName("data")
    val data: List<FavoriteResponse>,
    @SerialName("meta")
    val meta: FavoritesMetaResponse,
)
