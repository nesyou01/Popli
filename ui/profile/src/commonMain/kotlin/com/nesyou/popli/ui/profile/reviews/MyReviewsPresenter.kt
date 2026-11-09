package com.nesyou.popli.ui.profile.reviews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.user.paging.MyReviewsPager
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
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
        val summary = rememberScreenData { repository.getMyReviewsSummary() }
        val items = key(filter) {
            val scope = rememberCoroutineScope()
            remember { myReviewsPager(filter).flow.cachedIn(scope) }
        }

        return MyReviewsState(
            items = items,
            filter = filter,
            summary = summary.data,
            isLoadingSummary = summary.isLoading,
            summaryError = summary.hasError,
        ) { event ->
            when (event) {
                MyReviewsEvent.Back -> navigator.pop()
                MyReviewsEvent.RefreshSummary -> summary.refresh()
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
