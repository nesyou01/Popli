package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.for_you
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.common.components.ProductCard
import com.nesyou.popli.ui.common.components.fullWidthItem
import org.jetbrains.compose.resources.stringResource

internal fun LazyGridScope.homeFeedSection(
    feed: LazyPagingItems<HomeFeedItem>,
    favorites: Map<String, Boolean>,
    error: String?,
    onProductClick: (HomeFeedItem) -> Unit,
    onFavoriteChange: (HomeFeedItem, Boolean) -> Unit,
) {
    if (feed.itemCount > 0) {
        fullWidthItem(key = "feedHeading") {
            Heading(
                title = stringResource(Res.string.for_you),
                onSeeAllClicked = null,
            )
        }
    }
    error?.let { message ->
        fullWidthItem(key = "feedActionError") {
            Text(
                message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    items(
        count = feed.itemCount,
        key = feed.itemKey { it.productId },
        contentType = { "feedProduct" }
    ) { index ->
        feed[index]?.let { product ->
            ProductCard(
                product = product.copy(
                    isFavorited = favorites[product.productId] ?: product.isFavorited
                ),
                onClick = { onProductClick(product) },
                onFavoriteChange = {
                    onFavoriteChange(product, it)
                },
                modifier = Modifier.fillMaxWidth().padding(
                    start = if (index % 2 == 0) 16.dp else 0.dp,
                    end = if (index % 2 == 1) 16.dp else 0.dp,
                ),
            )
        }
    }

    val refresh = feed.loadState.refresh
    val append = feed.loadState.append
    if (refresh is LoadState.Loading && feed.itemCount == 0) {
        homeFeedLoadingSkeleton(count = 6)
    } else if (append is LoadState.Loading) {
        homeFeedLoadingSkeleton(count = 2, startIndex = feed.itemCount)
    }
    if (refresh is LoadState.Error || append is LoadState.Error) {
        fullWidthItem(key = "feedError") {
            ErrorState(onRetry = feed::retry)
        }
    }
}

private fun LazyGridScope.homeFeedLoadingSkeleton(count: Int, startIndex: Int = 0) {
    items(
        count = count,
        key = { "feedLoading$it" },
        contentType = { "feedLoading" },
    ) { index ->
        val column = (startIndex + index) % 2
        AuctionSkeleton(
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}.padding(
                start = if (column == 0) 16.dp else 0.dp,
                end = if (column == 1) 16.dp else 0.dp,
            ),
            endingSoon = true,
        )
    }
}
