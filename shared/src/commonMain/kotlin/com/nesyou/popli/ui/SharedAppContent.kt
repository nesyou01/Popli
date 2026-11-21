package com.nesyou.popli.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import com.nesyou.popli.data.user.session.AuthSessionManager
import com.nesyou.popli.ui.core.components.AppSnackbarHost
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import com.nesyou.popli.ui.core.theme.AppTheme
import com.nesyou.popli.ui.core.utils.LoadingOverlay
import com.nesyou.popli.ui.core.utils.LocalLoadingManager
import com.nesyou.popli.ui.core.utils.rememberLoadingManger
import com.nesyou.popli.ui.navigation.LoginScreen
import com.nesyou.popli.ui.navigation.MainScreen
import com.nesyou.popli.ui.navigation.OTPScreen
import com.nesyou.popli.ui.navigation.RegisterScreen
import com.nesyou.popli.utils.rememberCircuitNavigator
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.navstack.rememberSaveableNavStack
import com.slack.circuit.overlay.ContentWithOverlays
import com.slack.circuit.subcircuit.LocalSubCircuit
import com.slack.circuit.subcircuit.SubCircuit
import com.slack.circuitx.gesturenavigation.GestureNavigationDecorationFactory
import me.tatarka.inject.annotations.Inject

@Inject
class SharedAppContent(
    private val circuit: Circuit,
    private val subCircuit: SubCircuit,
    private val imageLoader: ImageLoader,
    private val sessionManager: AuthSessionManager,
) : AppContent {

    @Composable
    override operator fun invoke() {
        val navStack = rememberSaveableNavStack(
            root = RegisterScreen,
            circuitSaver = requireNotNull(circuit.circuitSaver)
        )
        val navigator = rememberCircuitNavigator(navStack)
        val loadingManager = rememberLoadingManger()
        val decoratorFactory = remember { GestureNavigationDecorationFactory() }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(sessionManager, navigator) {
            var wasSignedIn = false
            sessionManager.signedIn.collect { signedIn ->
                val root = navigator.peekBackStack().lastOrNull()
                if (!signedIn && (wasSignedIn || root == MainScreen || root == OTPScreen)) {
                    navigator.resetRoot(LoginScreen)
                }
                wasSignedIn = signedIn
            }
        }

        setSingletonImageLoaderFactory { imageLoader }

        CompositionLocalProvider(
            LocalSubCircuit provides subCircuit,
            LocalLoadingManager provides loadingManager,
            LocalSnackbarHostState provides snackbarHostState
        ) {
            AppTheme {
                Surface {
                    CircuitCompositionLocals(circuit) {
                        ContentWithOverlays {
                            NavigableCircuitContent(
                                navigator = navigator,
                                navStack = navStack,
                                decoratorFactory = decoratorFactory,
                            )
                        }
                    }
                }

                LoadingOverlay(loadingManager)

                AppSnackbarHost(snackbarHostState)
            }
        }
    }

}
