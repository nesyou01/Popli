package com.nesyou.popli.ui.auth.otp

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.OTPScreen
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
class OTPPresenter(
    @Assisted val navigator: Navigator,
) : Presenter<OTPState> {

    @Composable
    override fun present(): OTPState {

        return OTPState(
        ) { event ->
            when (event) {
                else -> {}
            }
        }
    }

}

@Inject
class OTPPresenterFactory(
    private val welcomePresenter: (Navigator) -> OTPPresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? = when (screen) {
        is OTPScreen -> welcomePresenter(navigator)
        else -> null
    }

}

