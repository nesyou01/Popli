package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class OrderCountsResponse(
    @SerialName("all")
    val all: Long,
    @SerialName("active")
    val active: Long,
    @SerialName("completed")
    val completed: Long,
)
