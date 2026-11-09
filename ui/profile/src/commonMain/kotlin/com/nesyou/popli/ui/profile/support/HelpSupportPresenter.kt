package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Composable
import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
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
        val home = rememberScreenData { repository.getSupport() }
        return HelpSupportState(
            home = home.data,
            isLoading = home.isLoading,
            hasError = home.hasError,
        ) { event ->
            when (event) {
                HelpSupportEvent.Back -> navigator.pop()
                HelpSupportEvent.Retry -> home.retry()
                is HelpSupportEvent.OpenTopic -> home.data?.topics?.firstOrNull { it.slug == event.slug }?.let { topic ->
                    navigator.goTo(SupportTopicScreen(
                        slug = topic.slug,
                        title = topic.title,
                        description = topic.description,
                        email = home.data?.email,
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
