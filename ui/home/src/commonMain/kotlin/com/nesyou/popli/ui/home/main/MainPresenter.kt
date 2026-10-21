package com.nesyou.popli.ui.home.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.ActivityScreen
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.nesyou.popli.ui.navigation.MainScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class MainPresenter : Presenter<MainState> {
    @Composable
    override fun present(): MainState {
        var mainScreen by remember { mutableStateOf<Screen>(ProfileScreen) }

        return MainState(
            mainScreen = mainScreen
        ) { event ->
            when (event) {
                MainEvent.Cart -> Unit

                is MainEvent.ChangeMainScreen ->
                    mainScreen = event.screen

                MainEvent.Notifications -> mainScreen = ActivityScreen

                MainEvent.Search -> mainScreen = ExploreScreen
            }
        }
    }
}

@Inject
class MainPresenterFactory(private val presenter: () -> MainPresenter) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is MainScreen) presenter() else null
}
