package com.nesyou.popli.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.empty_collection
import com.nesyou.popli.resources.load_more
import com.nesyou.popli.resources.retry
import com.nesyou.popli.ui.activity.notifications.NotificationsEvent
import com.nesyou.popli.ui.activity.notifications.NotificationsState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotificationList(state: NotificationsState) {
    val groups = state.notifications.groupBy { it.createdAt.substringBefore('T') }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        groups.entries.forEachIndexed { index, (group, notifications) ->
            item(key = "group:$group") {
                NotificationSectionHeader(
                    title = group,
                    showMarkAllRead = index == 0 && !state.loading && !state.updating && state.notifications.any { !it.isRead },
                    onMarkAllRead = { state.eventSink(NotificationsEvent.MarkAllRead) },
                )
            }
            items(items = notifications, key = { it.id }) { item ->
                NotificationRow(
                    item = item,
                    unread = !item.isRead,
                    onClick = { if (!item.isRead) state.eventSink(NotificationsEvent.Read(item.id)) },
                )
            }
        }
        if (state.loading) {
            notificationsLoadingSkeleton(initialLoading = state.notifications.isEmpty())
        }
        item(key = "status") {
            when {
                state.loading -> Unit
                state.error != null -> {
                    Text(text = state.error)
                    TextButton(onClick = { state.eventSink(NotificationsEvent.Retry) }) {
                        Text(text = stringResource(Res.string.retry))
                    }
                }
                state.notifications.isEmpty() -> Text(text = stringResource(Res.string.empty_collection))
                state.hasMore -> TextButton(
                    enabled = !state.updating,
                    onClick = { state.eventSink(NotificationsEvent.LoadMore) },
                ) {
                    Text(text = stringResource(Res.string.load_more))
                }
            }
        }
    }
}
