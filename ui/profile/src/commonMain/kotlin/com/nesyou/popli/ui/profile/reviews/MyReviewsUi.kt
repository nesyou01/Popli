package com.nesyou.popli.ui.profile.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.my_reviews
import com.nesyou.popli.resources.no_reviews_filter_description
import com.nesyou.popli.resources.no_reviews_yet
import com.nesyou.popli.resources.retry
import com.nesyou.popli.resources.reviews_summary_failed
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.common.components.PagerLazyColumn
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.nesyou.popli.ui.profile.components.MyReviewCard
import com.nesyou.popli.ui.profile.components.MyReviewCardSkeleton
import com.nesyou.popli.ui.profile.components.ReviewFilterTabs
import com.nesyou.popli.ui.profile.components.ReviewStatsCard
import com.nesyou.popli.ui.profile.components.ReviewStatsSkeleton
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
internal fun MyReviewsUi(state: MyReviewsState, modifier: Modifier = Modifier) {
    val items = state.items.collectAsLazyPagingItems()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.my_reviews)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(MyReviewsEvent.Back) }) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val summary = state.summary
            if (summary != null) {
                ReviewStatsCard(
                    count = summary.total,
                    averageRating = summary.averageRating,
                    positivePercentage = summary.positivePercentage,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            } else if (state.isLoadingSummary) {
                ReviewStatsSkeleton(modifier = Modifier.padding(horizontal = 16.dp))
            }
            if (state.summaryError) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.reviews_summary_failed),
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(onClick = { state.eventSink(MyReviewsEvent.RefreshSummary) }) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }
            ReviewFilterTabs(
                selected = state.filter,
                count = state::count,
                onSelect = { state.eventSink(MyReviewsEvent.FilterSelected(it)) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            PullToRefreshBox(
                modifier = Modifier.weight(1f),
                isRefreshing = items.loadState.refresh is LoadState.Loading && items.itemCount > 0,
                onRefresh = {
                    items.refresh()
                    state.eventSink(MyReviewsEvent.RefreshSummary)
                },
            ) {
                PagerLazyColumn(
                    items = items,
                    modifier = Modifier.fillMaxSize(),
                    skeleton = { MyReviewCardSkeleton() },
                    empty = {
                        EmptyState(
                            title = stringResource(Res.string.no_reviews_yet),
                            description = stringResource(Res.string.no_reviews_filter_description),
                            onRefresh = {
                                items.refresh()
                                state.eventSink(MyReviewsEvent.RefreshSummary)
                            },
                        )
                    },
                    content = { pagingItems ->
                        items(
                            count = pagingItems.itemCount,
                            key = pagingItems.itemKey { it.id },
                            contentType = { "review" },
                        ) { index ->
                            pagingItems[index]?.let { review ->
                                MyReviewCard(
                                    review = review,
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}
