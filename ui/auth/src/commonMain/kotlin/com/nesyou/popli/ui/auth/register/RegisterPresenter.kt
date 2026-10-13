package com.nesyou.popli.ui.auth.register

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.RegisterScreen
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
class RegisterPresenter(
    @Assisted val navigator: Navigator,
) : Presenter<RegisterState> {

    @Composable
    override fun present(): RegisterState {

        return RegisterState(
        ) { event ->
            when (event) {
                else -> {}
            }
        }
    }

}

@Inject
class RegisterPresenterFactory(
    private val welcomePresenter: (Navigator) -> RegisterPresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? = when (screen) {
        is RegisterScreen -> welcomePresenter(navigator)
        else -> null
    }

}

