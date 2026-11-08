package com.nesyou.popli.ui.profile.reviews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.models.ImmutableList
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
) : Presenter<MyReviewsState> {
    @Composable
    override fun present(): MyReviewsState {
        var reviews by remember { mutableStateOf(sampleReviews) }
        var filter by rememberSaveable { mutableStateOf(ReviewFilter.All) }
        var pendingDeletion by remember { mutableStateOf<WrittenReview?>(null) }
        return MyReviewsState(
            reviews = reviews,
            filter = filter,
            pendingDeletion = pendingDeletion,
        ) { event ->
            when (event) {
                MyReviewsEvent.Back -> navigator.pop()
                MyReviewsEvent.Write -> Unit
                is MyReviewsEvent.Edit -> Unit
                is MyReviewsEvent.FilterSelected -> filter = event.filter
                is MyReviewsEvent.Delete -> pendingDeletion = reviews.firstOrNull { it.id == event.id }
                MyReviewsEvent.DismissDelete -> pendingDeletion = null
                MyReviewsEvent.ConfirmDelete -> {
                    pendingDeletion?.let { review ->
                        reviews = ImmutableList(reviews.filterNot { it.id == review.id })
                    }
                    pendingDeletion = null
                }
            }
        }
    }
}

@Inject
class MyReviewsPresenterFactory(
    private val presenter: (Navigator) -> MyReviewsPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is MyReviewsScreen) presenter(navigator) else null
}
