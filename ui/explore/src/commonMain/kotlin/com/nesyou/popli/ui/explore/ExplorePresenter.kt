package com.nesyou.popli.ui.explore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.explore.repositories.ExploreRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class ExplorePresenter(
    @Assisted private val navigator: Navigator,
    private val repository: ExploreRepository
) : Presenter<ExploreState> {

    @Composable
    override fun present(): ExploreState {
        var query by rememberRetained { mutableStateOf("") }
        var category by rememberRetained { mutableStateOf<String?>(null) }

        val explore = rememberScreenData(key1 = category) { repository.getExplore(categoryId = category) }
        val error by produceState<String?>(initialValue = null, key1 = explore.error) {
            value = explore.error?.localizedMessage()
        }

        return ExploreState(
            data = explore.data,
            isLoading = explore.isLoading,
            error = if (explore.hasError) error else null,
            query = query,
            selectedCategoryId = category
        ) { event ->
            when (event) {
                is ExploreEvent.Search -> query = event.query
                is ExploreEvent.CategorySelected -> category = event.id
                ExploreEvent.Retry -> explore.retry()
                ExploreEvent.Browse -> navigator.goTo(AuctionListingsScreen(categoryId = category))
                is ExploreEvent.OpenAuction -> navigator.goTo(AuctionDetailsScreen(auctionId = event.id.toString()))
            }
        }
    }
}

@Inject
class ExplorePresenterFactory(
    private val presenter: (Navigator) -> ExplorePresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is ExploreScreen) presenter(navigator) else null
}
