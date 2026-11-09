package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class HelpSupportPresenter(
    @Assisted private val navigator: Navigator,
) : Presenter<HelpSupportState> {
    @Composable
    override fun present(): HelpSupportState {
        var selectedArticle by rememberSaveable { mutableStateOf<SupportArticle?>(null) }
        return HelpSupportState(selectedArticle = selectedArticle) { event ->
            when (event) {
                HelpSupportEvent.Back -> navigator.pop()
                is HelpSupportEvent.OpenArticle -> selectedArticle = event.article
                HelpSupportEvent.DismissArticle -> selectedArticle = null
            }
        }
    }
}

@Inject
class HelpSupportPresenterFactory(
    private val presenter: (Navigator) -> HelpSupportPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is HelpSupportScreen) presenter(navigator) else null
}
