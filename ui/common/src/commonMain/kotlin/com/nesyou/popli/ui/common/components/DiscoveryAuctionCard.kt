package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bid_count
import com.nesyou.popli.resources.current_bid
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_heart
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DiscoveryAuctionCard(
    modifier: Modifier = Modifier,
    auction: Auction,
    onClick: () -> Unit = {},
    endingSoon: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    var favorite by remember(
        auction.id,
        auction.isFavorited
    ) { mutableStateOf(auction.isFavorited) }

    ListingFrame(modifier = modifier, onClick = onClick) {
        Box {
            ListingMedia(
                url = auction.imageUrl,
                modifier = Modifier.fillMaxWidth().height(116.dp)
            )
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                shape = CircleShape,
                color = colors.surface,
            ) {
                IconToggleButton(
                    checked = favorite,
                    onCheckedChange = { favorite = it },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_heart),
                        contentDescription = stringResource(Res.string.favorite),
                        modifier = Modifier.size(18.dp),
                        tint = if (favorite) colors.primary else colors.onSurface,
                    )
                }
            }

            if (endingSoon) {
                val endsAt = remainingTime(auction.endsAt)

                if (endsAt != null) {
                    Surface(
                        shape = CircleShape,
                        color = colors.errorContainer,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .align(Alignment.BottomStart)
                            .offset(y = (14).dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 5.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painterResource(Res.drawable.ic_clock),
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = colors.tertiary
                            )

                            Text(
                                endsAt,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.error
                            )
                        }
                    }
                }
            }
        }
        Column(
            modifier = Modifier.padding(
                start = 10.dp, end = 10.dp, bottom = 10.dp, top = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                auction.title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                stringResource(Res.string.current_bid),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                formatBid(auction.currentBidMinor, auction.currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (endingSoon) Text(
                stringResource(Res.string.bid_count, auction.bidCount),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
