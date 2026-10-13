package com.nesyou.popli.ui.auth.otp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.code_sent_to
import com.nesyou.popli.resources.continue_
import com.nesyou.popli.resources.resend_action
import com.nesyou.popli.resources.resend_timer
import com.nesyou.popli.resources.verify_title
import com.nesyou.popli.ui.auth.components.AuthHeader
import com.nesyou.popli.ui.auth.components.BackTopBar
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.LargeLayout
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.OTPScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource


@Inject
class OTPUiFactory : Ui.Factory {

    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is OTPScreen -> ui<OTPState> { state, modifier ->
            OTPUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }

}

@Composable
fun OTPUi(state: OTPState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                onBack = { state.eventSink(OTPEvent.BackClicked) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(SCREEN_CONTENT_PADDING),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthHeader(
                title = stringResource(Res.string.verify_title),
                subTitle = stringResource(Res.string.code_sent_to, state.email)
            )

            LargeLayout {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OTPForm(state = state)

                    Spacer(Modifier.height(24.dp))

                    if (state.timerSeconds > 0) {
                        Text(
                            text = stringResource(
                                Res.string.resend_timer,
                                state.timerSeconds.toString().padStart(2, '0')
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        TextButton(onClick = { state.eventSink(OTPEvent.ResendClicked) }) {
                            Text(
                                text = stringResource(Res.string.resend_action),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    AppButton(
                        onClick = { state.eventSink(OTPEvent.ContinueClicked) },
                    ) {
                        Text(stringResource(Res.string.continue_))
                    }
                }
            }
        }
    }
}

@Composable
private fun OTPForm(state: OTPState) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Box(
            modifier = Modifier.size(80.dp).background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(20.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✉️", style = MaterialTheme.typography.headlineMedium)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.otpDigits.forEachIndexed { index, digit ->
                OTPDigitBox(
                    value = digit,
                    onValueChange = { v ->
                        state.eventSink(
                            OTPEvent.OTPDigitChanged(
                                index,
                                v.takeLast(1)
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun OTPDigitBox(value: String, onValueChange: (String) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor =
        if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bodyLarge = MaterialTheme.typography.bodyLarge

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.width(50.dp),
        singleLine = true,
        interactionSource = interactionSource,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        textStyle = TextStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = bodyLarge.fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = bodyLarge.fontFamily,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.height(60.dp)
                    .border(width = 2.dp, color = borderColor, shape = MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                innerTextField()
            }
        }
    )
}
