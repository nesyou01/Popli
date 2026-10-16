package com.nesyou.popli.ui.auth.register

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        var email by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var passwordConfirmation by remember { mutableStateOf("") }
        var isPasswordConfirmationVisible by remember { mutableStateOf(false) }
        var isPasswordVisible by remember { mutableStateOf(false) }

        return RegisterState(
            password = password,
            email = email,
            fullName = name,
            passwordConfirmation = passwordConfirmation,
            isPasswordVisible = isPasswordVisible,
            isPasswordConfirmationVisible = isPasswordConfirmationVisible
        ) { event ->
            when (event) {
                RegisterEvent.BackClicked -> navigator.pop()

                RegisterEvent.ContinueClicked -> TODO()

                is RegisterEvent.EmailChanged ->
                    email = event.value

                is RegisterEvent.FullNameChanged ->
                    name = event.value

                is RegisterEvent.PasswordChanged ->
                    password = event.value

                is RegisterEvent.PasswordConfirmationChanged ->
                    passwordConfirmation = event.value

                RegisterEvent.PrivacyClicked -> TODO()
                RegisterEvent.TermsClicked -> TODO()

                RegisterEvent.TogglePasswordVisibility ->
                    isPasswordVisible = !isPasswordVisible

                RegisterEvent.TogglePasswordConfirmationVisibility ->
                    isPasswordConfirmationVisible = !isPasswordConfirmationVisible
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

