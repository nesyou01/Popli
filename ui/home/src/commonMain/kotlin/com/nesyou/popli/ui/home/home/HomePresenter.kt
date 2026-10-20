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
import com.nesyou.popli.ui.navigation.HomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import me.tatarka.inject.annotations.Inject

@Inject
class HomePresenter(private val repository: HomeRepository) : Presenter<HomeState> {
    @Composable
    override fun present(): HomeState {
        var home by remember { mutableStateOf<Home?>(null) }
        var categories by remember { mutableStateOf(ImmutableList<Category>()) }
        var categoryId by remember { mutableStateOf<Long?>(null) }
        var loading by remember { mutableStateOf(true) }
        var failed by remember { mutableStateOf(false) }
        var attempt by remember { mutableIntStateOf(0) }

        LaunchedEffect(categoryId, attempt) {
            loading = true
            failed = false
            home = null
            try {
                val result = repository.getHome(categoryId = categoryId)
                home = result
                categories = ImmutableList(result.categories)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failed = true
            } finally {
                loading = false
            }
        }
        return HomeState(
            categories = categories,
            data = home,
            selectedCategoryId = categoryId,
            isLoading = loading,
            hasError = failed
        ) { event ->
            when (event) {
                is HomeEvent.CategorySelected ->
                    categoryId = event.id
                HomeEvent.Retry -> attempt++
            }
        }
    }
}

@Inject
class HomePresenterFactory(
    private val presenter: () -> HomePresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is HomeScreen) presenter() else null

}
