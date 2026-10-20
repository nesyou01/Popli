package com.nesyou.popli.ui.auth.register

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
class RegisterPresenter(
    @Assisted val navigator: Navigator,
    private val authRepository: AuthRepository,
) : Presenter<RegisterState> {

    @Composable
    override fun present(): RegisterState {
        val scope = rememberCoroutineScope()
        val loadingManager = currentLoadingManager
        val snackbarHostState = LocalSnackbarHostState.current
        var email by remember { mutableStateOf("test@gmail.com") }
        var name by remember { mutableStateOf("Youness Lagmah") }
        var password by remember { mutableStateOf("unessuness1") }
        var passwordConfirmation by remember { mutableStateOf("unessuness1") }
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
                is RegisterEvent.OnOAuthEvent -> {}

                RegisterEvent.BackClicked -> navigator.pop()

                RegisterEvent.ContinueClicked -> {
                    scope.launch {
                        register(
                            email = email,
                            name = name,
                            password = password,
                            passwordConfirmation = passwordConfirmation,
                            loadingManager = loadingManager,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }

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

    private suspend fun register(
        email: String,
        name: String,
        password: String,
        passwordConfirmation: String,
        loadingManager: LoadingManager,
        snackbarHostState: SnackbarHostState,
    ) {
        try {
            loadingManager.withLoading {
                if (authRepository.register(
                        email = email,
                        name = name,
                        password = password,
                        passwordConfirmation = passwordConfirmation
                    )
                ) {
                    navigator.resetRoot(OTPScreen)
                } else
                    error("Could not register")
            }
        } catch (e: Exception) {
            snackbarHostState.showSnackbar(e.localizedMessage())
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

