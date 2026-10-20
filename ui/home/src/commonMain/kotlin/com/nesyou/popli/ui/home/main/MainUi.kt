package com.nesyou.popli.ui.home.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.resources.ic_search
import com.nesyou.popli.resources.main_cart
import com.nesyou.popli.resources.main_notifications
import com.nesyou.popli.resources.main_search
import com.nesyou.popli.ui.core.components.AppIcon
import com.nesyou.popli.ui.core.components.AppLogo
import com.nesyou.popli.ui.home.components.MainBottomBar
import com.nesyou.popli.ui.navigation.MainScreen
import com.slack.circuit.foundation.CircuitContent
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class MainUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is MainScreen -> ui<MainState> { state, modifier -> MainUi(state, modifier) }
        else -> null
    }
}

@Composable
fun MainUi(
    state: MainState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { MainTopBar(state.eventSink) },
        bottomBar = {
            MainBottomBar(
                selectedTabScreen = state.mainScreen,
                onTabClicked = { state.eventSink(MainEvent.ChangeMainScreen(it)) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        CircuitContent(
            screen = state.mainScreen,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        )
    }
}


@Composable
private fun MainTopBar(eventSink: (MainEvent) -> Unit) {
    TopAppBar(
        title = {
            AppLogo()
        },
        actions = {
            IconButton(
                onClick = { eventSink(MainEvent.Search) }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_search,
                    label = Res.string.main_search
                )
            }

            IconButton(
                onClick = { eventSink(MainEvent.Notifications) }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_notification,
                    label = Res.string.main_notifications
                )
            }

            IconButton(
                onClick = { eventSink(MainEvent.Cart) }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_cart,
                    label = Res.string.main_cart
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        )
    )
}