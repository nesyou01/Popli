package com.nesyou.popli.data.notifications.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MarkAllReadResponse(
    @SerialName("updated_count") val updatedCount: Long,
)
