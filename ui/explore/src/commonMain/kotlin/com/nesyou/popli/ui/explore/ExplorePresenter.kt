package com.nesyou.popli.ui.explore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.explore.models.Explore
import com.nesyou.popli.domain.explore.repositories.ExploreRepository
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
        var category by rememberRetained { mutableStateOf<Long?>(null) }

        var data by remember { mutableStateOf<Explore?>(null) }
        var loading by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf<String?>(null) }
        var attempt by remember { mutableIntStateOf(0) }

        LaunchedEffect(category, attempt) {
            loading = true
            error = null

            try {
                data = repository.getExplore(categoryId = category)
            } catch (e: Exception) {
                error = e.localizedMessage()
            } finally {
                loading = false
            }
        }

        return ExploreState(
            data = data,
            isLoading = loading,
            error = error,
            query = query,
            selectedCategoryId = category
        ) { event ->
            when (event) {
                is ExploreEvent.Search -> query = event.query
                is ExploreEvent.CategorySelected -> category = event.id
                ExploreEvent.Retry -> attempt++
                ExploreEvent.Browse -> navigator.goTo(AuctionListingsScreen(categoryId = category))
                is ExploreEvent.OpenAuction -> navigator.goTo(AuctionDetailsScreen(event.id))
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
