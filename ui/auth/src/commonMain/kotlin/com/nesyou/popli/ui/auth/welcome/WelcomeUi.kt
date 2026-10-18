package com.nesyou.popli.ui.auth.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.continue_email
import com.nesyou.popli.resources.create_account
import com.nesyou.popli.resources.ic_email
import com.nesyou.popli.resources.welcome_already_have_account
import com.nesyou.popli.resources.welcome_log_in
import com.nesyou.popli.resources.welcome_or
import com.nesyou.popli.ui.auth.components.OrDivider
import com.nesyou.popli.ui.auth.components.SocialAuthButton
import com.nesyou.popli.ui.auth.oauth.OAuthLayout
import com.nesyou.popli.ui.auth.oauth.OAuthSubScreen
import com.nesyou.popli.ui.core.components.LargeLayout
import com.nesyou.popli.ui.navigation.WelcomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import com.slack.circuit.subcircuit.SubCircuitContent
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource


@Inject
class WelcomeUiFactory : Ui.Factory {

    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is WelcomeScreen -> ui<WelcomeState> { state, modifier ->
            WelcomeUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }

}

@Composable
fun WelcomeUi(
    state: WelcomeState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
    ) { paddingValues ->
        LargeLayout(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.weight(1f))

                BrandHeader(
                    modifier = Modifier.padding(bottom = 15.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                SocialAuthButtons(
                    onEvent = state.eventSink,
                    modifier = Modifier.fillMaxWidth(),
                )


                OrDivider(
                    text = stringResource(Res.string.welcome_or),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                )


                LogInSection(
                    onLogIn = { state.eventSink(WelcomeEvent.LogIn) },
                )

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BrandHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Popli",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.create_account),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SocialAuthButtons(
    onEvent: (WelcomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
    ) {
        SubCircuitContent(
            screen = OAuthSubScreen(layout = OAuthLayout.Column),
            outerEventSink = { onEvent(WelcomeEvent.OnOAuthEvent(it)) },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))

        SocialAuthButton(
            icon = Res.drawable.ic_email,
            text = stringResource(Res.string.continue_email),
            onClick = { onEvent(WelcomeEvent.ContinueWithEmail) },
            iconTint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LogInSection(
    onLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.welcome_already_have_account),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )

        TextButton(onClick = onLogIn) {
            Text(
                text = stringResource(Res.string.welcome_log_in),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
