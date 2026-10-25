package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auctions_for_you
import com.nesyou.popli.ui.common.components.AuctionCard
import com.nesyou.popli.ui.common.components.Heading
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionGrid(
    auctions: ImmutableList<Auction>,
    onAuctionClick: (Long) -> Unit,
    onSeeAllClicked: (title: String) -> Unit
) {
    val title = stringResource(Res.string.auctions_for_you)

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Heading(
            title = title,
            onSeeAllClicked = { onSeeAllClicked(title) }
        )

        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            auctions.forEach { auction ->
                AuctionCard(
                    auction = auction,
                    onClick = { onAuctionClick(auction.id) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
