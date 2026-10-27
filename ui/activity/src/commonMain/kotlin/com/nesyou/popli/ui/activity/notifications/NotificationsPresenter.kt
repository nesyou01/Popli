package com.nesyou.popli.ui.activity.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.NotificationsScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class NotificationsPresenter(@Assisted private val navigator: Navigator) : Presenter<NotificationsState> {
    @Composable
    override fun present(): NotificationsState {
        var category by rememberRetained { mutableStateOf(NotificationCategory.All) }
        var readIds by rememberRetained { mutableStateOf(emptySet<Int>()) }
        return NotificationsState(category = category, readIds = readIds) { event ->
            when (event) {
                NotificationsEvent.Back -> navigator.pop()
                NotificationsEvent.MarkAllRead -> readIds = (0..8).toSet()
                is NotificationsEvent.SelectCategory -> category = event.category
                is NotificationsEvent.Read -> readIds = readIds + event.id
            }
        }
    }
}

@Inject
class NotificationsPresenterFactory(
    private val presenter: (Navigator) -> NotificationsPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is NotificationsScreen) presenter(navigator) else null
}
