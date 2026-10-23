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
import com.nesyou.popli.ui.common.components.AuctionCard
import com.nesyou.popli.ui.common.components.Heading

@Composable
internal fun EndingSoonSection(auctions: ImmutableList<Auction>, onSeeAllClicked: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(title = Res.string.ending_soon, clock = true, onSeeAllClicked = onSeeAllClicked)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = auctions,
                key = { it.id }
            ) { auction ->
                AuctionCard(
                    auction = auction,
                    modifier = Modifier.width(150.dp),
                    compact = true
                )
            }
        }
    }
}
