package com.nesyou.popli.ui.profile.profile

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class ProfilePresenter : Presenter<ProfileState> {
    @Composable
    override fun present(): ProfileState = ProfileState { }
}

@Inject
class ProfilePresenterFactory(
    private val presenter: () -> ProfilePresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is ProfileScreen) presenter() else null
}
