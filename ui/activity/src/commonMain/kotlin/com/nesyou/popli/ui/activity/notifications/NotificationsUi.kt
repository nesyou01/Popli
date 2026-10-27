package com.nesyou.popli.ui.activity.notifications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.notifications
import com.nesyou.popli.ui.activity.components.NotificationFilters
import com.nesyou.popli.ui.activity.components.NotificationList
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.NotificationsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class NotificationsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is NotificationsScreen -> ui<NotificationsState> { state, modifier ->
            NotificationsUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }
}

@Composable
fun NotificationsUi(
    state: NotificationsState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            NotificationsTopBar(onBack = { state.eventSink(NotificationsEvent.Back) })
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding)
        ) {
            NotificationFilters(
                selectedCategory = state.category,
                onCategorySelected = { state.eventSink(NotificationsEvent.SelectCategory(it)) },
            )

            NotificationList(state = state)
        }
    }
}

@Composable
private fun NotificationsTopBar(onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    TopAppBar(
        title = {
            Text(stringResource(Res.string.notifications))
        },
        navigationIcon = {
            BackIconButton(
                onClick = onBack
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
    )
}
