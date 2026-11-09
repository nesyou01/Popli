package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.review_filter_all
import com.nesyou.popli.resources.review_filter_negative
import com.nesyou.popli.resources.review_filter_neutral
import com.nesyou.popli.resources.review_filter_positive
import com.nesyou.popli.ui.core.components.AppTab
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReviewFilterTabs(
    selected: MyReviewsFilter,
    count: (MyReviewsFilter) -> Long,
    onSelect: (MyReviewsFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    ItemFilterTabs(modifier = modifier) {
        MyReviewsFilter.entries.forEach { filter ->
            AppTab(
                label = stringResource(
                    when (filter) {
                        MyReviewsFilter.All -> Res.string.review_filter_all
                        MyReviewsFilter.Positive -> Res.string.review_filter_positive
                        MyReviewsFilter.Neutral -> Res.string.review_filter_neutral
                        MyReviewsFilter.Negative -> Res.string.review_filter_negative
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
