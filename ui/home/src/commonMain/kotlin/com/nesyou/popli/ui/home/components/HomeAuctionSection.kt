package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.common.components.ProductCard

@Composable
internal fun HomeAuctionSection(
    title: String,
    auctions: ImmutableList<HomeFeedItem>,
    favorites: Map<String, Boolean>,
    onAuctionClick: (HomeFeedItem) -> Unit,
    onFavoriteChange: (HomeFeedItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    clock: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Heading(title = title, clock = clock, onSeeAllClicked = null)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items = auctions, key = { it.productId }) { auction ->
                ProductCard(
                    product = auction.copy(
                        isFavorited = favorites[auction.productId] ?: auction.isFavorited,
                    ),
                    onClick = { onAuctionClick(auction) },
                    onFavoriteChange = { onFavoriteChange(auction, it) },
                    modifier = Modifier.width(150.dp),
                )
            }
        }
    }
}
