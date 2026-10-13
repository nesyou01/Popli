package com.nesyou.popli.ui.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.continue_
import com.nesyou.popli.resources.email_label
import com.nesyou.popli.resources.email_placeholder
import com.nesyou.popli.resources.fullname_label
import com.nesyou.popli.resources.fullname_placeholder
import com.nesyou.popli.resources.password_label
import com.nesyou.popli.resources.password_placeholder
import com.nesyou.popli.resources.subtitle
import com.nesyou.popli.resources.title
import com.nesyou.popli.resources.validation_min_length
import com.nesyou.popli.resources.validation_special
import com.nesyou.popli.ui.auth.components.AuthHeader
import com.nesyou.popli.ui.auth.components.BackTopBar
import com.nesyou.popli.ui.auth.components.FormField
import com.nesyou.popli.ui.auth.components.TermsAndPrivacyText
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.LargeLayout
import com.nesyou.popli.ui.core.components.MediumLayout
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.RegisterScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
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
                Column {
                    RegisterForm(
                        state = state
                    )

                    Spacer(Modifier.height(32.dp))

                    AppButton(
                        onClick = {
                            state.eventSink(RegisterEvent.ContinueClicked)
                        }
                    ) {
                        Text(stringResource(Res.string.continue_))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            MediumLayout {
                TermsAndPrivacyText(
                    modifier = Modifier.fillMaxWidth(),
                    onTermsClicked = {},
                    onPrivacyClicked = {}
                )
            }
        }
    }
}

@Composable
private fun RegisterForm(
    state: RegisterState
) {
    FormField(
        label = stringResource(Res.string.email_label),
        value = state.email,
        placeholder = stringResource(Res.string.email_placeholder),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        onValueChange = { state.eventSink(RegisterEvent.EmailChanged(it)) }
    )

    Spacer(Modifier.height(16.dp))

    FormField(
        label = stringResource(Res.string.fullname_label),
        value = state.fullName,
        placeholder = stringResource(Res.string.fullname_placeholder),
        onValueChange = { state.eventSink(RegisterEvent.FullNameChanged(it)) }
    )

    Spacer(Modifier.height(16.dp))

    FormField(
        label = stringResource(Res.string.password_label),
        value = state.password,
        placeholder = stringResource(Res.string.password_placeholder),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        isPassword = true,
        isVisible = state.isPasswordVisible,
        onToggleVisibility = { state.eventSink(RegisterEvent.TogglePasswordVisibility) },
        onValueChange = { state.eventSink(RegisterEvent.PasswordChanged(it)) }
    )

    Spacer(Modifier.height(12.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ValidationRow(
            text = stringResource(Res.string.validation_min_length),
            isValid = state.hasMinLength
        )
        ValidationRow(
            text = stringResource(Res.string.validation_special),
            isValid = state.hasNumberOrSpecial
        )
    }
}


@Composable
private fun ValidationRow(text: String, isValid: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isValid) "✓" else "○",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
