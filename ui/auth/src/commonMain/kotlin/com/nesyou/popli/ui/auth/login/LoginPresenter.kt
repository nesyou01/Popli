package com.nesyou.popli.ui.auth.login

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.LoginScreen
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
class LoginPresenter(
    @Assisted val navigator: Navigator,
) : Presenter<LoginState> {

    @Composable
    override fun present(): LoginState {

        return LoginState(
        ) { event ->
            when (event) {
                else -> {}
            }
        }
    }

}

@Inject
class LoginPresenterFactory(
    private val welcomePresenter: (Navigator) -> LoginPresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? = when (screen) {
        is LoginScreen -> welcomePresenter(navigator)
        else -> null
    }

}

