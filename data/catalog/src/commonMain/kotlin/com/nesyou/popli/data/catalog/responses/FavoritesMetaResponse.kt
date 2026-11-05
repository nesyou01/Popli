package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FavoritesMetaResponse(
    @SerialName("current_page")
    val currentPage: Int,
    @SerialName("last_page")
    val lastPage: Int,
    @SerialName("per_page")
    val perPage: Int,
    @SerialName("total")
    val total: Long,
    @SerialName("counts")
    val counts: FavoriteCountsResponse,
)
