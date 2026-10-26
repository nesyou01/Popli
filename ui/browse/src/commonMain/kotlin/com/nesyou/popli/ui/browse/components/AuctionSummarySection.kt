package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.home.models.ProductCondition
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bid_count
import com.nesyou.popli.resources.bidding_unavailable
import com.nesyou.popli.resources.current_bid
import com.nesyou.popli.resources.fair
import com.nesyou.popli.resources.good
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.like_new
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.place_bid
import com.nesyou.popli.resources.time_left
import com.nesyou.popli.resources.used
import com.nesyou.popli.ui.common.components.formatBid
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionSummarySection(
    auction: AuctionDetails,
    time: String,
    onPlaceBid: () -> Unit,
) {
    DetailSection {
        Column {
            Text(
                text = auction.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(4.dp))

            DetailCaption(
                text = auction.itemDetails.firstOrNull { it.key == "condition" }?.value ?: stringResource(
                    when (auction.condition) {
                        ProductCondition.New -> Res.string.new_label
                        ProductCondition.LikeNew -> Res.string.like_new
                        ProductCondition.Good -> Res.string.good
                        ProductCondition.Fair -> Res.string.fair
                        ProductCondition.Used -> Res.string.used
                    }
                ),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                DetailCaption(text = stringResource(Res.string.current_bid))

                Text(
                    text = formatBid(
                        minor = auction.currentBidMinor,
                        currency = auction.currency,
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )

                DetailCaption(
                    text = stringResource(Res.string.bid_count, auction.bidCount)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                VerticalDivider(
                    modifier = Modifier.height(58.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                Column(horizontalAlignment = Alignment.Start) {
                    DetailCaption(text = stringResource(Res.string.time_left))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter =
                                painterResource(
                                    Res.drawable.ic_clock
                                ),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = time,
                            color = MaterialTheme.colorScheme.error,
                            style =
                                MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp
                                ),
                            fontWeight = FontWeight.Bold,
                        )
                    }

                }
            }
        }

        DetailBidButton(onClick = onPlaceBid, enabled = false) {
            Text(text = stringResource(Res.string.place_bid))
        }

        DetailCaption(text = stringResource(Res.string.bidding_unavailable))
    }
}
