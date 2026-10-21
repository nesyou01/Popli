package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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

@Composable
internal fun AuctionGrid(auctions: ImmutableList<Auction>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(Res.string.auctions_for_you)

        auctions.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { auction ->
                    AuctionCard(
                        auction = auction,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
