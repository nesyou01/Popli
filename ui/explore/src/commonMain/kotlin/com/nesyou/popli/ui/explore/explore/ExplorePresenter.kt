package com.nesyou.popli.ui.explore.explore

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class ExplorePresenter : Presenter<ExploreState> {
    @Composable
    override fun present(): ExploreState = ExploreState { }
}

@Inject
class ExplorePresenterFactory(
    private val presenter: () -> ExplorePresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is ExploreScreen) presenter() else null
}
