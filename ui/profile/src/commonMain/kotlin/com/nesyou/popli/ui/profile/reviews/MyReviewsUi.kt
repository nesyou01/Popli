package com.nesyou.popli.ui.profile.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.my_reviews
import com.nesyou.popli.resources.no_reviews_filter_description
import com.nesyou.popli.resources.no_reviews_yet
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.nesyou.popli.ui.profile.components.MyReviewCard
import com.nesyou.popli.ui.profile.components.ReviewFilterTabs
import com.nesyou.popli.ui.profile.components.ReviewStatsCard
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class MyReviewsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is MyReviewsScreen) ui<MyReviewsState> { state, modifier ->
            MyReviewsUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun MyReviewsUi(
    state: MyReviewsState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column {
                        Text(stringResource(Res.string.my_reviews))
                    }
                },
                navigationIcon = {
                    BackIconButton(
                        onClick = { state.eventSink(MyReviewsEvent.Back) }
                    )
                }
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "statistics") {
                ReviewStatsCard(
                    count = state.reviews.size,
                    averageRating = state.averageRating,
                    positivePercentage = state.positivePercentage,
                )
            }

            item(key = "filters") {
                ReviewFilterTabs(
                    selected = state.filter,
                    count = state::count,
                    onSelect = { state.eventSink(MyReviewsEvent.FilterSelected(it)) },
                )
            }

            if (state.filteredReviews.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = stringResource(Res.string.no_reviews_yet),
                        description = stringResource(Res.string.no_reviews_filter_description),
                    )
                }
            }

            items(
                items = state.filteredReviews,
                key = { it.id },
                contentType = { "review" }
            ) { review ->
                MyReviewCard(
                    review = review,
                    onEdit = { state.eventSink(MyReviewsEvent.Edit(review.id)) },
                    onDelete = { state.eventSink(MyReviewsEvent.Delete(review.id)) },
                )
            }
        }
    }
}
