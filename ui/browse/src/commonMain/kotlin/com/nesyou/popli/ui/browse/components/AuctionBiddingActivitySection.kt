package com.nesyou.popli.ui.browse.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bidding_activity
import com.nesyou.popli.resources.show_less
import com.nesyou.popli.resources.view_all
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.common.utils.formatRelativeDate
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionBiddingActivitySection(
    auction: AuctionDetails,
) {
    var allBids by rememberSaveable { mutableStateOf(false) }

    DetailSection(
        spaceBetween = 10.dp
    ) {
        DetailHeading(
            text = stringResource(Res.string.bidding_activity),
            action =
                stringResource(
                    if (allBids) Res.string.show_less else Res.string.view_all
                ),
            onClick = { allBids = !allBids },
        )
        auction.biddingActivity.take(if (allBids) Int.MAX_VALUE else 5).forEach { bid ->
            BidRow(
                name = bid.bidder.username ?: bid.bidder.name,
                avatarUrl = bid.bidder.avatarUrl,
                amount = formatBid(
                    minor = bid.amountMinor,
                    currency = auction.currency,
                ),
                time = formatRelativeDate(value = bid.createdAt),
            )
        }
    }
}
