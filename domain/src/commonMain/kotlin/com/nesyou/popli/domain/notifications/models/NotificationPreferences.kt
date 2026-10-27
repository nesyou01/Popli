package com.nesyou.popli.domain.notifications.models

data class NotificationPreferences(
    val bids: Boolean,
    val messages: Boolean,
    val system: Boolean,
)
