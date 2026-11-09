package com.nesyou.popli.ui.profile.policies

import androidx.compose.runtime.Composable
import com.nesyou.popli.domain.policies.repositories.PoliciesRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
import com.nesyou.popli.ui.navigation.PolicyScreen
import com.nesyou.popli.ui.navigation.TermsPoliciesScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class TermsPoliciesPresenter(
    @Assisted private val navigator: Navigator,
    private val repository: PoliciesRepository,
) : Presenter<TermsPoliciesState> {
    @Composable
    override fun present(): TermsPoliciesState {
        val policies = rememberScreenData { repository.getPolicies() }

        return TermsPoliciesState(
            policies = policies.data,
            isLoading = policies.isLoading,
            hasError = policies.hasError,
        ) { event ->
            when (event) {
                TermsPoliciesEvent.Back -> navigator.pop()
                TermsPoliciesEvent.Retry -> policies.retry()
                is TermsPoliciesEvent.OpenPolicy -> policies.data?.firstOrNull { it.id == event.id }
                    ?.let { policy ->
                        navigator.goTo(PolicyScreen(id = policy.id, title = policy.title))
                    }
            }
        }
    }
}

@Inject
class TermsPoliciesPresenterFactory(
    private val presenter: (Navigator) -> TermsPoliciesPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is TermsPoliciesScreen) presenter(navigator) else null
}
