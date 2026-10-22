package com.nesyou.popli.ui.reels

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.ReelsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class ReelsPresenter : Presenter<ReelsState> {
    @Composable
    override fun present(): ReelsState = ReelsState { }
}

@Inject
class ReelsPresenterFactory(
    private val presenter: () -> ReelsPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is ReelsScreen) presenter() else null
}
