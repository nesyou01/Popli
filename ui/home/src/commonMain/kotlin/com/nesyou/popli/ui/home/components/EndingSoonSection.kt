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
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ending_soon
import com.nesyou.popli.ui.common.components.DiscoveryAuctionCard
import com.nesyou.popli.ui.common.components.Heading
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EndingSoonSection(
    auctions: ImmutableList<Auction>,
    onAuctionClick: (Long) -> Unit,
    onSeeAllClicked: (title: String) -> Unit
) {
    val title = stringResource(Res.string.ending_soon)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(
            title = title,
            clock = true,
            onSeeAllClicked = { onSeeAllClicked(title) }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = auctions,
                key = { it.id }
            ) { auction ->
                DiscoveryAuctionCard(
                    auction = auction,
                    onClick = { onAuctionClick(auction.id) },
                    modifier = Modifier.width(150.dp),
                    endingSoon = true
                )
            }
        }
    }
}
