package com.nesyou.popli.ui.home.home

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.HomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class HomePresenter : Presenter<HomeState> {
    @Composable
    override fun present(): HomeState = HomeState { }
}

@Inject
class HomePresenterFactory(
    private val presenter: () -> HomePresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is HomeScreen) presenter() else null

}
