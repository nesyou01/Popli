package com.nesyou.popli.ui.auth.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.confirm_password_label
import com.nesyou.popli.resources.continue_
import com.nesyou.popli.resources.email_label
import com.nesyou.popli.resources.email_placeholder
import com.nesyou.popli.resources.fullname_label
import com.nesyou.popli.resources.fullname_placeholder
import com.nesyou.popli.resources.password_label
import com.nesyou.popli.resources.password_placeholder
import com.nesyou.popli.resources.subtitle
import com.nesyou.popli.resources.title
import com.nesyou.popli.ui.auth.components.AuthHeader
import com.nesyou.popli.ui.auth.components.BackTopBar
import com.nesyou.popli.ui.auth.components.FormField
import com.nesyou.popli.ui.auth.components.PasswordValidation
import com.nesyou.popli.ui.auth.components.TermsAndPrivacyText
import com.nesyou.popli.ui.auth.oauth.OAuthSubScreen
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.common.validation.Validator
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.LargeLayout
import com.nesyou.popli.ui.core.components.MediumLayout
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.RegisterScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import com.slack.circuit.subcircuit.SubCircuitContent
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource


@Inject
class RegisterUiFactory : Ui.Factory {

    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is RegisterScreen -> ui<RegisterState> { state, modifier ->
            RegisterUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }

}


@Composable
fun RegisterUi(
    state: RegisterState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                onBack = { state.eventSink(RegisterEvent.BackClicked) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(SCREEN_CONTENT_PADDING)
        ) {
            AuthHeader(
                title = stringResource(Res.string.title),
                subTitle = stringResource(Res.string.subtitle)
            )

            LargeLayout {
                RegisterForm(
                    state = state
                )
            }

            Spacer(Modifier.height(30.dp))

            MediumLayout {
                Column {
                    SubCircuitContent(
                        screen = OAuthSubScreen(),
                        outerEventSink = { state.eventSink(RegisterEvent.OnOAuthEvent(it)) }
                    )

                    Spacer(Modifier.height(32.dp))

                    TermsAndPrivacyText(
                        modifier = Modifier.fillMaxWidth(),
                        onTermsClicked = {},
                        onPrivacyClicked = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun RegisterForm(
    state: RegisterState
) {
    var passwordFocused by remember { mutableStateOf(false) }
    var emailValidator by remember { mutableStateOf<ValidationResult?>(null) }
    var nameValidator by remember { mutableStateOf<ValidationResult?>(null) }
    var passwordValidator by remember { mutableStateOf<ValidationResult?>(null) }
    var passwordConfirmationValidator by remember { mutableStateOf<ValidationResult?>(null) }

    Column {
        FormField(
            label = stringResource(Res.string.email_label),
            value = state.email,
            placeholder = stringResource(Res.string.email_placeholder),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            onValueChange = {
                emailValidator = null
                state.eventSink(RegisterEvent.EmailChanged(it))
            },
            error = emailValidator?.errorMsg()
        )

        Spacer(Modifier.height(12.dp))

        FormField(
            label = stringResource(Res.string.fullname_label),
            value = state.fullName,
            placeholder = stringResource(Res.string.fullname_placeholder),
            onValueChange = {
                nameValidator = null
                state.eventSink(RegisterEvent.FullNameChanged(it))
            },
            error = nameValidator?.errorMsg()
        )

        Spacer(Modifier.height(12.dp))

        FormField(
            label = stringResource(Res.string.password_label),
            value = state.password,
            placeholder = stringResource(Res.string.password_placeholder),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isPassword = true,
            isVisible = state.isPasswordVisible,
            onToggleVisibility = { state.eventSink(RegisterEvent.TogglePasswordVisibility) },
            onValueChange = {
                passwordValidator = null
                state.eventSink(RegisterEvent.PasswordChanged(it))
            },
            modifier = Modifier.onFocusEvent {
                passwordFocused = it.isFocused
            },
            error = passwordValidator?.errorMsg()
        )

        Spacer(Modifier.height(12.dp))

        PasswordValidation(
            password = state.password,
            isVisible = passwordFocused
        )

        FormField(
            label = stringResource(Res.string.confirm_password_label),
            value = state.passwordConfirmation,
            placeholder = stringResource(Res.string.password_placeholder),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isPassword = true,
            isVisible = state.isPasswordConfirmationVisible,
            onToggleVisibility = { state.eventSink(RegisterEvent.TogglePasswordConfirmationVisibility) },
            onValueChange = {
                passwordConfirmationValidator = null
                state.eventSink(RegisterEvent.PasswordConfirmationChanged(it))
            },
            error = passwordConfirmationValidator?.errorMsg()
        )

        Spacer(Modifier.height(32.dp))

        AppButton(
            onClick = {
                emailValidator = Validator.validateEmail(state.email)
                nameValidator = Validator.fullNameValidator(state.fullName)
                passwordValidator = Validator.validatePassword(state.password)
                passwordConfirmationValidator =
                    Validator.validatePasswordConfirmation(
                        state.password,
                        state.passwordConfirmation
                    )

                if (
                    Validator.allValid(
                        nameValidator,
                        emailValidator,
                        passwordValidator,
                        passwordConfirmationValidator
                    )
                ) {
                    state.eventSink(RegisterEvent.ContinueClicked)
                }
            }
        ) {
            Text(stringResource(Res.string.continue_))
        }
    }
}
