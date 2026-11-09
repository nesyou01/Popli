package com.nesyou.popli.data.support.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PolicyResponse(
    val id: Long,
    val title: String,
    val slug: String,
    val description: String,
    val icon: String,
    @SerialName("icon_url") val iconUrl: String,
    @SerialName("effective_at") val effectiveAt: String?,
)
