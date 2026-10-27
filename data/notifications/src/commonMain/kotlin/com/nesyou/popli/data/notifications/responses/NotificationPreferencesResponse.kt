package com.nesyou.popli.data.notifications.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class NotificationPreferencesResponse(
    @SerialName("bids") val bids: Boolean,
    @SerialName("messages") val messages: Boolean,
    @SerialName("system") val system: Boolean,
)
