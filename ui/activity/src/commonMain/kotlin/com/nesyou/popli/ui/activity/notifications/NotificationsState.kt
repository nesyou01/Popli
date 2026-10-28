package com.nesyou.popli.ui.activity.notifications

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.notifications.models.Notification
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class NotificationsState(
    val category: NotificationCategory,
    val notifications: List<Notification>,
    val loading: Boolean,
    val hasMore: Boolean,
    val updating: Boolean,
    val error: String?,
    val eventSink: (NotificationsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface NotificationsEvent : CircuitUiEvent {
    data object Back : NotificationsEvent
    data object MarkAllRead : NotificationsEvent
    data object LoadMore : NotificationsEvent
    data object DismissError : NotificationsEvent
    data object Retry : NotificationsEvent
    data class SelectCategory(val category: NotificationCategory) : NotificationsEvent
    data class Read(val id: String) : NotificationsEvent
}
