package com.nesyou.popli.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.common.components.DiscoveryAuctionCard
import com.nesyou.popli.ui.common.components.Heading
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ListingSection(
    title: StringResource,
    listings: ImmutableList<Auction>,
    endingSoon: Boolean = false,
    onClick: (Long) -> Unit,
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
            items(items = listings, key = { it.id }) { listing ->
                DiscoveryAuctionCard(
                    auction = listing,
                    modifier = Modifier.width(156.dp),
                    endingSoon = endingSoon,
                    onClick = { onClick(listing.id) },
                )
            }
        }
    }
}
