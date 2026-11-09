package com.nesyou.popli.ui.profile.policies

import androidx.compose.runtime.Composable
import com.nesyou.popli.domain.policies.repositories.PoliciesRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
import com.nesyou.popli.ui.navigation.PolicyScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class PolicyPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: PolicyScreen,
    private val repository: PoliciesRepository,
) : Presenter<PolicyState> {

    @Composable
    override fun present(): PolicyState {
        val details = rememberScreenData { repository.getPolicy(id = screen.id) }

        return PolicyState(
            title = details.data?.policy?.title ?: screen.title,
            details = details.data,
            isLoading = details.isLoading,
            hasError = details.hasError,
        ) { event ->
            when (event) {
                PolicyEvent.Back -> navigator.pop()
                PolicyEvent.Retry -> details.retry()
            }
        }
    }
}

@Inject
class PolicyPresenterFactory(
    private val presenter: (Navigator, PolicyScreen) -> PolicyPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is PolicyScreen) presenter(navigator, screen) else null
}
