package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.review_filter_all
import com.nesyou.popli.resources.review_filter_negative
import com.nesyou.popli.resources.review_filter_neutral
import com.nesyou.popli.resources.review_filter_positive
import com.nesyou.popli.ui.core.components.AppTab
import com.nesyou.popli.ui.profile.reviews.ReviewFilter
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReviewFilterTabs(
    selected: ReviewFilter,
    count: (ReviewFilter) -> Int,
    onSelect: (ReviewFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItemFilterTabs(modifier = modifier) {
        ReviewFilter.entries.forEach { filter ->
            AppTab(
                label = stringResource(
                    when (filter) {
                        ReviewFilter.All -> Res.string.review_filter_all
                        ReviewFilter.Positive -> Res.string.review_filter_positive
                        ReviewFilter.Neutral -> Res.string.review_filter_neutral
                        ReviewFilter.Negative -> Res.string.review_filter_negative
                    },
                    count(filter),
                ),
                selected = selected == filter,
                onClick = { onSelect(filter) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
