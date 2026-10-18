package com.nesyou.popli.ui.auth.oauth

import androidx.compose.runtime.Composable
import com.slack.circuit.subcircuit.SubPresenter
import com.slack.circuit.subcircuit.SubPresenterFactory
import com.slack.circuit.subcircuit.SubScreen
import me.tatarka.inject.annotations.Inject

@Inject
class OAuthPresenter : SubPresenter<OAuthEvent, OAuthState> {
    @Composable
    override fun present(outerEventSink: (OAuthEvent) -> Unit): OAuthState =
        OAuthState { event ->
            when (event) {
                OAuthUiEvent.AppleClicked -> Unit
                OAuthUiEvent.GoogleClicked -> Unit
                OAuthUiEvent.FacebookClicked -> Unit
            }
        }
}

@Inject
class OAuthPresenterFactory(
    private val presenter: () -> OAuthPresenter,
) : SubPresenterFactory {
    override fun create(screen: SubScreen<*>): SubPresenter<*, *>? = when (screen) {
        is OAuthSubScreen -> presenter()
        else -> null
    }
}
