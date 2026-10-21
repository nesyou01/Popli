package com.nesyou.popli.ui.explore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class ExplorePresenter : Presenter<ExploreState> {
    @Composable
    override fun present(): ExploreState {
        var query by rememberRetained { mutableStateOf("") }
        var category by rememberRetained { mutableStateOf<Long?>(null) }

        return ExploreState(
            query = query,
            selectedCategoryId = category
        ) { event ->
            when (event) {
                is ExploreEvent.Search -> query = event.query
                is ExploreEvent.CategorySelected -> category = event.id
            }
        }
    }
}

@Inject
class ExplorePresenterFactory(
    private val presenter: () -> ExplorePresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is ExploreScreen) presenter() else null
}
