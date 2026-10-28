package com.nesyou.popli.ui.activity.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.notifications.models.Notification
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import com.nesyou.popli.domain.notifications.repositories.NotificationsRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.NotificationsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class NotificationsPresenter(
    @Assisted private val navigator: Navigator,
    private val repository: NotificationsRepository,
) : Presenter<NotificationsState> {

    @Composable
    override fun present(): NotificationsState {
        var category by remember { mutableStateOf(NotificationCategory.All) }
        var notifications by remember(category) { mutableStateOf(emptyList<Notification>()) }
        var loading by remember(category) { mutableStateOf(true) }
        var nextPage by remember(category) { mutableStateOf(1) }
        var hasMore by remember(category) { mutableStateOf(true) }
        var error by remember(category) { mutableStateOf<String?>(null) }
        var updating by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        suspend fun load() {
            val requestedCategory = category
            loading = true
            error = null
            try {
                val page =
                    repository.getNotifications(category = requestedCategory, page = nextPage)
                if (category == requestedCategory) {
                    notifications = (notifications + page.data).distinctBy { it.id }
                    nextPage = page.currentPage + 1
                    hasMore = page.hasNextPage
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (category == requestedCategory) error = e.localizedMessage()
            } finally {
                if (category == requestedCategory) loading = false
            }
        }

        LaunchedEffect(category) { load() }

        return NotificationsState(
            category = category,
            notifications = notifications,
            loading = loading,
            hasMore = hasMore,
            updating = updating,
            error = error,
        ) { event ->
            when (event) {
                NotificationsEvent.DismissError -> {}

                NotificationsEvent.Back -> navigator.pop()

                is NotificationsEvent.SelectCategory -> category = event.category

                NotificationsEvent.Retry, NotificationsEvent.LoadMore -> {
                    if (!loading && !updating && hasMore) {
                        loading = true
                        scope.launch { load() }
                    }
                }

                NotificationsEvent.MarkAllRead, is NotificationsEvent.Read -> {
                    if (!updating && !loading) {
                        updating = true
                        scope.launch {
                            try {
                                when (event) {
                                    NotificationsEvent.MarkAllRead -> {
                                        repository.markAllAsRead()
                                        notifications = notifications.map { it.copy(isRead = true) }
                                    }

                                    is NotificationsEvent.Read -> {
                                        repository.markAsRead(id = event.id)
                                        notifications = notifications.map {
                                            if (it.id == event.id) it.copy(isRead = true) else it
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                            } finally {
                                updating = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Inject
class NotificationsPresenterFactory(
    private val presenter: (Navigator) -> NotificationsPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is NotificationsScreen) presenter(navigator) else null
}
