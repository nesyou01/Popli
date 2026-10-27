package com.nesyou.popli.domain.notifications.models

data class Notification(
    val id: String,
    val type: String,
    val category: NotificationCategory,
    val title: String,
    val body: String?,
    val imageUrl: String?,
    val target: NotificationTarget?,
    val isRead: Boolean,
    val readAt: String?,
    val createdAt: String,
)

data class NotificationTarget(
    val type: String,
    val id: String,
)
