package com.nesyou.popli.data.notifications.requests

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class NotificationPreferencesRequest(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("bids") val bids: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("messages") val messages: Boolean? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("system") val system: Boolean? = null,
)
