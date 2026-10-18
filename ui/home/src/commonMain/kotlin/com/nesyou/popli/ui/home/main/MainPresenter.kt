package com.nesyou.popli.ui.home.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.MainScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class MainPresenter : Presenter<MainState> {
    @Composable
    override fun present(): MainState {
        var destination by rememberSaveable { mutableStateOf(MainDestination.Home) }
        return MainState(destination) { event ->
            destination = when (event) {
                is MainEvent.SelectDestination -> event.destination
                MainEvent.Search -> MainDestination.Explore
                MainEvent.Notifications -> MainDestination.Activity
                MainEvent.Cart -> destination
            }
        }
    }
}

@Inject
class MainPresenterFactory(private val presenter: () -> MainPresenter) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is MainScreen) presenter() else null
}
