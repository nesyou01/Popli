package com.nesyou.popli.ui.home.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.nesyou.popli.ui.navigation.HomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class HomePresenter(
    @Assisted private val navigator: Navigator,
    private val repository: HomeRepository
) : Presenter<HomeState> {

    @Composable
    override fun present(): HomeState {
        var home by remember { mutableStateOf<Home?>(null) }
        var categories by remember { mutableStateOf(ImmutableList<Category>()) }
        var categoriesFailed by remember { mutableStateOf(false) }
        var categoryId by remember { mutableStateOf<Long?>(null) }
        var loadingHome by remember { mutableStateOf(true) }
        var loadingCategories by remember { mutableStateOf(true) }
        var failed by remember { mutableStateOf(false) }
        var attempt by remember { mutableIntStateOf(0) }

        LaunchedEffect(attempt) {
            categoriesFailed = false
            try {
                categories = repository.getCategories()
            } catch (_: Exception) {
                categoriesFailed = true
            } finally {
                loadingCategories = false
            }
        }

        LaunchedEffect(categoryId, attempt) {
            loadingHome = true
            failed = false
            home = null
            try {
                home = repository.getHome(categoryId = categoryId)
            } catch (_: Exception) {
                failed = true
            } finally {
                loadingHome = false
            }
        }

        return HomeState(
            data = home,
            categories = categories,
            selectedCategoryId = categoryId,
            isLoadingHome = loadingHome,
            isLoadingCategories = loadingCategories,
            hasError = failed || categoriesFailed
        ) { event ->
            when (event) {
                is HomeEvent.CategorySelected ->
                    categoryId = event.id

                is HomeEvent.OpenAuction -> navigator.goTo(com.nesyou.popli.ui.navigation.AuctionDetailsScreen(event.id))
                HomeEvent.Retry -> attempt++

                is HomeEvent.SeeAllAuctions ->
                    navigator.goTo(
                        AuctionListingsScreen(
                            category = event.name,
                            categoryId = categoryId,
                            feed = event.feed,
                        )
                    )
            }
        }
    }
}

@Inject
class HomePresenterFactory(
    private val presenter: (Navigator) -> HomePresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is HomeScreen) presenter(navigator) else null

}
