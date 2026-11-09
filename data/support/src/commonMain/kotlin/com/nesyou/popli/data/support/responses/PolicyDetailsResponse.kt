package com.nesyou.popli.data.support.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PolicyDetailsResponse(
    val id: Long,
    val title: String,
    val slug: String,
    val description: String,
    val icon: String,
    @SerialName("icon_url") val iconUrl: String,
    @SerialName("effective_at") val effectiveAt: String?,
    val body: String,
    @SerialName("body_format") val bodyFormat: String,
    @SerialName("updated_at") val updatedAt: String?,
)
