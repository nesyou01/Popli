package com.nesyou.popli.domain.notifications.repositories

import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.notifications.models.Notification
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import com.nesyou.popli.domain.notifications.models.NotificationPreferences

interface NotificationsRepository {
    suspend fun getNotifications(
        category: NotificationCategory = NotificationCategory.All,
        unreadOnly: Boolean = false,
        page: Int = 1,
        perPage: Int = 20,
    ): Page<Notification>

    suspend fun markAsRead(id: String)

    suspend fun markAllAsRead(): Long

    suspend fun getPreferences(): NotificationPreferences

    suspend fun updatePreferences(
        bids: Boolean? = null,
        messages: Boolean? = null,
        system: Boolean? = null,
    )
}
