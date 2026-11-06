package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bid_count
import com.nesyou.popli.resources.buy_now
import com.nesyou.popli.resources.current_bid
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.ic_heart
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProductCard(
    product: HomeFeedItem,
    onClick: () -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val isAuction = product.sellingMethod == "auction"

    ListingFrame(
        modifier = modifier,
        onClick = onClick
    ) {
        Box {
            ListingMedia(
                url = product.imageUrl,
                modifier = Modifier.fillMaxWidth().height(116.dp),
            )
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                shape = CircleShape,
                color = colors.surface,
            ) {
                IconToggleButton(
                    checked = product.isFavorited,
                    onCheckedChange = onFavoriteChange,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_heart),
                        contentDescription = stringResource(Res.string.favorite),
                        modifier = Modifier.size(18.dp),
                        tint = if (product.isFavorited) colors.primary else colors.onSurface,
                    )
                }
            }
            if (isAuction) {
                product.endsAt?.let { endsAt ->
                    AuctionTimeBadge(
                        endsAt = endsAt,
                        modifier = Modifier.padding(start = 10.dp)
                            .align(Alignment.BottomStart).offset(y = 14.dp),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(
                start = 10.dp, end = 10.dp, bottom = 10.dp,
                top = if (isAuction && product.endsAt != null) 20.dp else 10.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = product.title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isAuction || product.sellingMethod == "fixed_price") {
                Text(
                    text = stringResource(
                        if (isAuction) Res.string.current_bid else Res.string.buy_now
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                text = formatBid(product.priceMinor, product.currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            if (isAuction) {
                product.bidCount?.let { count ->
                    Text(
                        text = stringResource(Res.string.bid_count, count),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }

            }
        }
    }
}
