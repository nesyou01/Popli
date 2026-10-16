package com.nesyou.popli.ui.auth.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var isPasswordVisible by remember { mutableStateOf(false) }

        return LoginState(
            email = email,
            password = password,
            isPasswordVisible = isPasswordVisible
        ) { event ->
            when (event) {
                LoginEvent.AppleClicked -> TODO()

                LoginEvent.BackClicked -> TODO()

                is LoginEvent.EmailChanged ->
                    email = event.value

                is LoginEvent.PasswordChanged ->
                    password = event.value

                LoginEvent.FacebookClicked -> TODO()

                LoginEvent.ForgotPasswordClicked -> TODO()

                LoginEvent.GoogleClicked -> TODO()

                LoginEvent.LoginClicked -> TODO()

                LoginEvent.SignUpClicked -> TODO()

                LoginEvent.TogglePasswordVisibility ->
                    isPasswordVisible = !isPasswordVisible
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

