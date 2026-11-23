package com.nesyou.popli.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.common.components.ProductCard
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ListingSection(
    title: StringResource,
    listings: ImmutableList<HomeFeedItem>,
    endingSoon: Boolean = false,
    onClick: (String) -> Unit,
    onSeeAll: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Heading(title = stringResource(title), clock = endingSoon, onSeeAllClicked = onSeeAll)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = listings, key = { it.productId }) { listing ->
                var favorite by remember(listing.productId, listing.isFavorited) {
                    mutableStateOf(listing.isFavorited)
                }
                ProductCard(
                    product = listing.copy(isFavorited = favorite),
                    modifier = Modifier.width(156.dp),
                    onFavoriteChange = { favorite = it },
                    onClick = { listing.auctionId?.let(onClick) },
                )
            }
        }
    }
}
