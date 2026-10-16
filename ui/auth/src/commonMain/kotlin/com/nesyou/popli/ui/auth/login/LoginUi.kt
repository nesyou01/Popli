package com.nesyou.popli.ui.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.app_name
import com.nesyou.popli.resources.dont_have_account
import com.nesyou.popli.resources.email_label
import com.nesyou.popli.resources.email_placeholder
import com.nesyou.popli.resources.forgot_password
import com.nesyou.popli.resources.ic_apple
import com.nesyou.popli.resources.ic_facebook
import com.nesyou.popli.resources.ic_google
import com.nesyou.popli.resources.log_in
import com.nesyou.popli.resources.or_continue_with
import com.nesyou.popli.resources.password_label
import com.nesyou.popli.resources.password_placeholder
import com.nesyou.popli.resources.sign_up
import com.nesyou.popli.resources.welcome_back_subtitle
import com.nesyou.popli.resources.welcome_back_title
import com.nesyou.popli.ui.auth.components.AuthHeader
import com.nesyou.popli.ui.auth.components.BackTopBar
import com.nesyou.popli.ui.auth.components.FormField
import com.nesyou.popli.ui.auth.components.OrDivider
import com.nesyou.popli.ui.auth.components.SocialButton
import com.nesyou.popli.ui.auth.utils.ValidationResult
import com.nesyou.popli.ui.auth.utils.Validator
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.LargeLayout
import com.nesyou.popli.ui.core.components.MediumLayout
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.LoginScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource


@Inject
class LoginUiFactory : Ui.Factory {

    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is LoginScreen -> ui<LoginState> { state, modifier ->
            LoginUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }

}


@Composable
fun LoginUi(
    state: LoginState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                onBack = { state.eventSink(LoginEvent.BackClicked) }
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
                title = stringResource(Res.string.welcome_back_title),
                subTitle = stringResource(
                    Res.string.welcome_back_subtitle,
                    stringResource(Res.string.app_name)
                )
            )

            LargeLayout {
                LoginForm(state = state)
            }

            Spacer(Modifier.height(32.dp))

            MediumLayout {
                Column {
                    OrDivider(
                        text = stringResource(Res.string.or_continue_with)
                    )

                    Spacer(Modifier.height(30.dp))

                    SocialButtonsRow(
                        onAppleClicked = { state.eventSink(LoginEvent.AppleClicked) },
                        onGoogleClicked = { state.eventSink(LoginEvent.GoogleClicked) },
                        onFacebookClicked = { state.eventSink(LoginEvent.FacebookClicked) }
                    )

                    Spacer(Modifier.height(32.dp))

                    SignUpPrompt(
                        modifier = Modifier.fillMaxWidth(),
                        onSignUpClicked = { state.eventSink(LoginEvent.SignUpClicked) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginForm(
    state: LoginState
) {
    var emailValidator by remember { mutableStateOf<ValidationResult?>(null) }
    var passwordValidator by remember { mutableStateOf<ValidationResult?>(null) }

    Column {
        FormField(
            label = stringResource(Res.string.email_label),
            value = state.email,
            placeholder = stringResource(Res.string.email_placeholder),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            onValueChange = {
                emailValidator = null
                state.eventSink(LoginEvent.EmailChanged(it))
            },
            error = emailValidator?.errorMsg()
        )

        Spacer(Modifier.height(16.dp))

        FormField(
            label = stringResource(Res.string.password_label),
            value = state.password,
            placeholder = stringResource(Res.string.password_placeholder),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isPassword = true,
            isVisible = state.isPasswordVisible,
            onToggleVisibility = { state.eventSink(LoginEvent.TogglePasswordVisibility) },
            onValueChange = {
                passwordValidator = null
                state.eventSink(LoginEvent.PasswordChanged(it))
            },
            error = passwordValidator?.errorMsg()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { state.eventSink(LoginEvent.ForgotPasswordClicked) },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(Res.string.forgot_password),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        AppButton(
            onClick = {
                emailValidator = Validator.validateEmailForLogin(state.email)
                passwordValidator = Validator.validatePasswordForLogin(state.password)

                if (Validator.allValid(emailValidator, passwordValidator))
                    state.eventSink(LoginEvent.LoginClicked)
            }
        ) {
            Text(stringResource(Res.string.log_in))
        }
    }
}


@Composable
private fun SocialButtonsRow(
    onAppleClicked: () -> Unit,
    onGoogleClicked: () -> Unit,
    onFacebookClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SocialButton(
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_apple,
            contentDescription = "Apple",
            tint = MaterialTheme.colorScheme.onSurface,
            onClick = onAppleClicked
        )

        SocialButton(
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_google,
            contentDescription = "Google",
            onClick = onGoogleClicked
        )

        SocialButton(
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_facebook,
            contentDescription = "Facebook",
            onClick = onFacebookClicked
        )
    }
}


@Composable
private fun SignUpPrompt(
    onSignUpClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.dont_have_account),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextButton(
            onClick = onSignUpClicked,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        ) {
            Text(
                text = stringResource(Res.string.sign_up),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
