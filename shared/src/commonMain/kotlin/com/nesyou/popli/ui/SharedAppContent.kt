package com.nesyou.popli.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.nesyou.popli.ui.core.theme.AppTheme
import com.nesyou.popli.ui.navigation.RegisterScreen
import com.nesyou.popli.utils.rememberCircuitNavigator
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.navstack.rememberSaveableNavStack
import com.slack.circuitx.gesturenavigation.GestureNavigationDecorationFactory
import me.tatarka.inject.annotations.Inject

@Inject
class SharedAppContent(
    private val circuit: Circuit
) : AppContent {

    @Composable
    override operator fun invoke() {
        val navStack = rememberSaveableNavStack(
            root = RegisterScreen,
            circuitSaver = requireNotNull(circuit.circuitSaver)
        )
        val navigator = rememberCircuitNavigator(navStack)
        val decoratorFactory = remember { GestureNavigationDecorationFactory() }

        AppTheme {
            CircuitCompositionLocals(circuit) {
                NavigableCircuitContent(
                    navigator = navigator,
                    navStack = navStack,
                    decoratorFactory = decoratorFactory,
                )
            }
        }
    }

}
