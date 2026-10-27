package com.nesyou.popli.data.notifications.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class NotificationResponse(
    @SerialName("id") val id: String,
    @SerialName("type") val type: String,
    @SerialName("category") val category: String,
    @SerialName("title") val title: String,
    @SerialName("body") val body: String?,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("target") val target: NotificationTargetResponse?,
    @SerialName("is_read") val isRead: Boolean,
    @SerialName("read_at") val readAt: String?,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
internal data class NotificationTargetResponse(
    @SerialName("type") val type: String,
    @SerialName("id") val id: String,
)
