package com.nesyou.popli.ui.activity.notifications

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

@Immutable
internal data class NotificationItem(
    val id: Int,
    val title: StringResource,
    val body: StringResource,
    val time: StringResource,
    val group: StringResource,
    val category: NotificationCategory,
    val icon: DrawableResource,
    val image: String? = null,
    val avatar: Boolean = false,
    val unread: Boolean = false,
    val positive: Boolean = false,
    val urgent: Boolean = false,
)

enum class NotificationCategory { All, Bids, Messages, System }

@Stable
data class NotificationsState(
    val category: NotificationCategory,
    val readIds: Set<Int>,
    val eventSink: (NotificationsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface NotificationsEvent : CircuitUiEvent {
    data object Back : NotificationsEvent
    data object MarkAllRead : NotificationsEvent
    data class SelectCategory(val category: NotificationCategory) : NotificationsEvent
    data class Read(val id: Int) : NotificationsEvent
}
