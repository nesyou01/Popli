package com.nesyou.popli.ui.home.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.cart
import com.nesyou.popli.resources.discover_products
import com.nesyou.popli.resources.explore
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.resources.notifications
import com.nesyou.popli.resources.profile
import com.nesyou.popli.resources.reels
import com.nesyou.popli.ui.core.components.AppIcon
import com.nesyou.popli.ui.core.components.AppLogo
import com.nesyou.popli.ui.home.components.MainBottomBar
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.nesyou.popli.ui.navigation.MainScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.navigation.ReelsScreen
import com.slack.circuit.foundation.CircuitContent
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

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
        topBar = {
            if (state.mainScreen !is ReelsScreen) {
                MainTopBar(
                    state.eventSink,
                    state.mainScreen
                )
            }
        },
        bottomBar = {
            MainBottomBar(
                selectedTabScreen = state.mainScreen,
                onTabClicked = { state.eventSink(MainEvent.ChangeMainScreen(it)) }
            )
        },
        contentWindowInsets = WindowInsets()
    ) { padding ->
        CircuitContent(
            screen = state.mainScreen,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            onNavEvent = { state.eventSink(MainEvent.OnNavEvent(it)) }
        )
    }
}


@Composable
private fun MainTopBar(
    eventSink: (MainEvent) -> Unit,
    mainScreen: Screen
) {
    val title = when (mainScreen) {
        is ExploreScreen -> Res.string.explore
        is ReelsScreen -> Res.string.reels
        is ProfileScreen -> Res.string.profile
        else -> null
    }
    TopAppBar(
        title = {
            if (title == null) {
                AppLogo()
            } else {
                Column {
                    Text(
                        text = stringResource(title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    if (mainScreen is ExploreScreen) {
                        Text(
                            text = stringResource(Res.string.discover_products),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        actions = {
            IconButton(
                onClick = { eventSink(MainEvent.Notifications) }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_notification,
                    label = Res.string.notifications
                )
            }

            IconButton(
                onClick = { eventSink(MainEvent.Cart) }
            ) {
                AppIcon(
                    icon = Res.drawable.ic_cart,
                    label = Res.string.cart
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        )
    )
}