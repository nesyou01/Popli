package com.nesyou.popli.ui.browse.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bidding_activity
import com.nesyou.popli.resources.show_less
import com.nesyou.popli.resources.view_all
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionBiddingActivitySection(
    currentBid: Int,
    bidCount: Int,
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
        val names =
            listOf(
                "yassine.ma",
                "kicks.maroc",
                "sneakerlover",
                "ayoub.s",
                "casablanca.sneaks",
                "amine.s",
                "layla.ma",
                "omar.k",
            )

        if (bidCount > 8)
            BidRow(name = "you", amount = currentBid, time = "now")

        names.take(if (allBids) 8 else 5).forEachIndexed { index, name ->
            BidRow(
                name = name,
                amount = 540 - index * 20,
                time =
                    listOf(
                        "2 minutes ago",
                        "12 minutes ago",
                        "28 minutes ago",
                        "1 hour ago",
                        "2 hours ago",
                        "3 hours ago",
                        "4 hours ago",
                        "5 hours ago",
                    )[index],
            )
        }
    }
}
