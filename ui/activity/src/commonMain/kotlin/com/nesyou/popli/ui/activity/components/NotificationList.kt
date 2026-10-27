package com.nesyou.popli.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.notification_today
import com.nesyou.popli.ui.activity.notifications.NotificationCategory
import com.nesyou.popli.ui.activity.notifications.NotificationsEvent
import com.nesyou.popli.ui.activity.notifications.NotificationsState
import com.nesyou.popli.ui.activity.notifications.sampleNotifications

@Composable
internal fun NotificationList(state: NotificationsState) {
    val colors = MaterialTheme.colorScheme
    val groups =
        sampleNotifications.filter { state.category == NotificationCategory.All || it.category == state.category }
            .groupBy { it.group }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        groups.forEach { (group, notifications) ->
            item(key = group.key) {
                NotificationSectionHeader(
                    title = group,
                    showMarkAllRead = group == Res.string.notification_today,
                    onMarkAllRead = { state.eventSink(NotificationsEvent.MarkAllRead) },
                )
            }

            items(items = notifications, key = { it.id }) { item ->
                NotificationRow(
                    item = item,
                    unread = item.unread && item.id !in state.readIds,
                    onClick = { state.eventSink(NotificationsEvent.Read(item.id)) })
                if (!item.unread && item != notifications.last()) HorizontalDivider(
                    modifier = Modifier.padding(
                        start = 88.dp
                    ), color = colors.outlineVariant.copy(alpha = .6f)
                )
            }
        }
    }
}
