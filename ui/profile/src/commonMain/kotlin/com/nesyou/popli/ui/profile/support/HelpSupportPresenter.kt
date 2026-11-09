package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.SupportTopicScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class HelpSupportPresenter(
    @Assisted private val navigator: Navigator,
    private val repository: SupportRepository,
) : Presenter<HelpSupportState> {
    @Composable
    override fun present(): HelpSupportState {
        var home by remember { mutableStateOf<SupportHome?>(null) }
        var isLoading by remember { mutableStateOf(true) }
        var hasError by remember { mutableStateOf(false) }
        var attempt by remember { mutableIntStateOf(0) }
        LaunchedEffect(attempt) {
            isLoading = true
            hasError = false
            try {
                home = repository.getSupport()
            } catch (_: Exception) {
                hasError = true
            } finally {
                isLoading = false
            }
        }
        return HelpSupportState(
            home = home,
            isLoading = isLoading,
            hasError = hasError,
        ) { event ->
            when (event) {
                HelpSupportEvent.Back -> navigator.pop()
                HelpSupportEvent.Retry -> if (!isLoading) attempt++
                is HelpSupportEvent.OpenTopic -> home?.topics?.firstOrNull { it.slug == event.slug }?.let { topic ->
                    navigator.goTo(SupportTopicScreen(
                        slug = topic.slug,
                        title = topic.title,
                        description = topic.description,
                        email = home?.email,
                    ))
                }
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
