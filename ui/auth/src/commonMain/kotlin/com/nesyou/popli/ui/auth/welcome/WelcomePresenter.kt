package com.nesyou.popli.ui.auth.welcome

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.LoginScreen
import com.nesyou.popli.ui.navigation.RegisterScreen
import com.nesyou.popli.ui.navigation.WelcomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject


//
// Created by Youness Lagmah on 9/9/26.
//

@Inject
class WelcomePresenter(
    @Assisted val navigator: Navigator,
) : Presenter<WelcomeState> {

    @Composable
    override fun present(): WelcomeState {

        return WelcomeState(
        ) { event ->
            when (event) {
                is WelcomeEvent.OnOAuthEvent -> {}

                is WelcomeEvent.ContinueWithEmail ->
                    navigator.goTo(RegisterScreen)

                is WelcomeEvent.LogIn ->
                    navigator.goTo(LoginScreen)
            }
        }
    }

}

@Inject
class WelcomePresenterFactory(
    private val welcomePresenter: (Navigator) -> WelcomePresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? = when (screen) {
        is WelcomeScreen -> welcomePresenter(navigator)
        else -> null
    }

}

