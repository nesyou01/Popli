package com.nesyou.popli.ui.profile.reviews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.user.paging.MyReviewsPager
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class MyReviewsPresenter(
    @Assisted private val navigator: Navigator,
    private val repository: ProfileRepository,
    private val myReviewsPager: MyReviewsPager,
) : Presenter<MyReviewsState> {
    @Composable
    override fun present(): MyReviewsState {
        var filter by rememberSaveable { mutableStateOf(MyReviewsFilter.All) }
        var summary by remember { mutableStateOf<MyReviewsSummary?>(null) }
        var summaryError by remember { mutableStateOf(false) }
        var isLoadingSummary by remember { mutableStateOf(true) }
        var summaryGeneration by remember { mutableIntStateOf(0) }
        val items = key(filter) {
            val scope = rememberCoroutineScope()
            remember { myReviewsPager(filter).flow.cachedIn(scope) }
        }

        LaunchedEffect(summaryGeneration) {
            isLoadingSummary = true
            summaryError = false
            try {
                summary = repository.getMyReviewsSummary()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                summaryError = true
            } finally {
                isLoadingSummary = false
            }
        }

        return MyReviewsState(
            items = items,
            filter = filter,
            summary = summary,
            isLoadingSummary = isLoadingSummary,
            summaryError = summaryError,
        ) { event ->
            when (event) {
                MyReviewsEvent.Back -> navigator.pop()
                MyReviewsEvent.RefreshSummary -> summaryGeneration++
                is MyReviewsEvent.FilterSelected -> filter = event.filter
            }
        }
    }
}

@Inject
class MyReviewsPresenterFactory(
    private val presenter: (Navigator) -> MyReviewsPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is MyReviewsScreen) presenter(navigator) else null
}
