package com.nesyou.popli.ui.auth.welcome

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.ui.navigation.WelcomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject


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

}
