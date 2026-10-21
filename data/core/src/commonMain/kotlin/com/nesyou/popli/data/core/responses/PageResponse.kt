package com.nesyou.popli.data.core.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PageResponse<T>(
    @SerialName("data")
    val data: List<T>,
    @SerialName("meta")
    val meta: PageMetaResponse,
)

@Serializable
data class PageMetaResponse(
    @SerialName("current_page")
    val currentPage: Int,
    @SerialName("last_page")
    val lastPage: Int,
    @SerialName("per_page")
    val perPage: Int,
    @SerialName("total")
    val total: Long,
)
