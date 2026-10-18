package com.nesyou.popli.ui.activity.activity

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.ActivityScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class ActivityPresenter : Presenter<ActivityState> {
    @Composable
    override fun present(): ActivityState = ActivityState { }
}

@Inject
class ActivityPresenterFactory(
    private val presenter: () -> ActivityPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is ActivityScreen) presenter() else null
}
