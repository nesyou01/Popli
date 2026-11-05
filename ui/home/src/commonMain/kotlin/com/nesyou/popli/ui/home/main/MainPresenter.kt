package com.nesyou.popli.ui.home.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.CartScreen
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.nesyou.popli.ui.navigation.HomeScreen
import com.nesyou.popli.ui.navigation.MainScreen
import com.nesyou.popli.ui.navigation.NotificationsScreen
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.foundation.onNavEvent
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class MainPresenter(
    @Assisted private val navigator: Navigator
) : Presenter<MainState> {

    @Composable
    override fun present(): MainState {
        var mainScreen by retain { mutableStateOf<Screen>(HomeScreen) }

        return MainState(
            mainScreen = mainScreen
        ) { event ->
            when (event) {
                MainEvent.Cart -> navigator.goTo(CartScreen)

                is MainEvent.ChangeMainScreen ->
                    if (event.screen is SellScreen)
                        navigator.goTo(event.screen)
                    else
                        mainScreen = event.screen

                MainEvent.Notifications -> navigator.goTo(NotificationsScreen)

                MainEvent.Search -> mainScreen = ExploreScreen

                is MainEvent.OnNavEvent ->
                    navigator.onNavEvent(event.navEvent)

            }
        }
    }

}

@Inject
class MainPresenterFactory(private val presenter: (Navigator) -> MainPresenter) :
    Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is MainScreen) presenter(navigator) else null
}
