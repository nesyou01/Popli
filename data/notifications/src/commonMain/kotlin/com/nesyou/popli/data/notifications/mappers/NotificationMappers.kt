package com.nesyou.popli.data.notifications.mappers

import com.nesyou.popli.data.notifications.responses.NotificationPreferencesResponse
import com.nesyou.popli.data.notifications.responses.NotificationResponse
import com.nesyou.popli.domain.notifications.models.Notification
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import com.nesyou.popli.domain.notifications.models.NotificationPreferences
import com.nesyou.popli.domain.notifications.models.NotificationTarget

internal fun NotificationResponse.toDomain(): Notification = Notification(
    id = id,
    type = type,
    category = NotificationCategory.entries.first { it.value == category },
    title = title,
    body = body,
    imageUrl = imageUrl,
    target = target?.let { NotificationTarget(type = it.type, id = it.id) },
    isRead = isRead,
    readAt = readAt,
    createdAt = createdAt,
)

internal fun NotificationPreferencesResponse.toDomain(): NotificationPreferences = NotificationPreferences(
    bids = bids,
    messages = messages,
    system = system,
)
