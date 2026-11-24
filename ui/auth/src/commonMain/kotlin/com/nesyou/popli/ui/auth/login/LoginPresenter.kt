package com.nesyou.popli.ui.auth.login

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.user.repositories.AuthRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.currentLoadingManager
import com.nesyou.popli.ui.navigation.LoginScreen
import com.nesyou.popli.ui.navigation.OTPScreen
import com.nesyou.popli.ui.navigation.RegisterScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject


//
// Created by Youness Lagmah on 9/9/26.
//

@Inject
class LoginPresenter(
    @Assisted val navigator: Navigator,
    private val authRepository: AuthRepository,
) : Presenter<LoginState> {

    @Composable
    override fun present(): LoginState {
        val scope = rememberCoroutineScope()
        var email by remember { mutableStateOf("demo.alex@example.test") }
        var password by remember { mutableStateOf("testtest1") }
        var isPasswordVisible by remember { mutableStateOf(false) }
        val loadingManager = currentLoadingManager
        val snackbarHostState = LocalSnackbarHostState.current

        return LoginState(
            email = email,
            password = password,
            isPasswordVisible = isPasswordVisible
        ) { event ->
            when (event) {
                is LoginEvent.OnOAuthEvent -> TODO()

                LoginEvent.BackClicked ->
                    navigator.pop()

                is LoginEvent.EmailChanged ->
                    email = event.value

                is LoginEvent.PasswordChanged ->
                    password = event.value

                LoginEvent.ForgotPasswordClicked -> TODO()

                LoginEvent.LoginClicked -> {
                    scope.launch {
                        login(
                            email = email,
                            password = password,
                            loadingManager = loadingManager,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }

                LoginEvent.SignUpClicked ->
                    navigator.apply {
                        pop()
                        goTo(RegisterScreen)
                    }

                LoginEvent.TogglePasswordVisibility ->
                    isPasswordVisible = !isPasswordVisible
            }
        }
    }

    private suspend fun login(
        email: String,
        password: String,
        loadingManager: LoadingManager,
        snackbarHostState: SnackbarHostState,
    ) {
        try {
            loadingManager.withLoading {
                if (authRepository.login(id = email, password = password))
                    navigator.resetRoot(OTPScreen)
                else
                    error("Could not log in")
            }
        } catch (e: Exception) {
            snackbarHostState.showSnackbar(e.localizedMessage())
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

