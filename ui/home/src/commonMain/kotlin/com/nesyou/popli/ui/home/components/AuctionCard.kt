package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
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
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bid_amount
import com.nesyou.popli.resources.bid_count
import com.nesyou.popli.resources.ends_in
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.ui.core.components.Badge
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionCard(
    title: StringResource,
    seller: StringResource,
    price: String,
    bids: Int,
    time: String,
    modifier: Modifier,
    compact: Boolean = false
) {
    ListingFrame(modifier) {
        Box {
            EmptyMedia(Modifier.fillMaxWidth().height(100.dp))
            var favorite by remember { mutableStateOf(false) }
            IconToggleButton(
                checked = favorite,
                onCheckedChange = { favorite = it },
                modifier = Modifier.align(Alignment.TopEnd).size(40.dp)
            ) {
                Icon(
                    painterResource(Res.drawable.ic_heart),
                    stringResource(Res.string.favorite),
                    Modifier.size(20.dp),
                    tint = if (favorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (compact) Badge(time, Modifier.padding(6.dp))
        }
        Column(
            Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (compact) Text(
                stringResource(Res.string.bid_amount, price),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(title),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact) CurrentBid(price)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(Res.string.bid_count, bids),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!compact) {
                    Text(
                        stringResource(Res.string.ends_in, time),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Seller(seller, compact)
        }
    }
}
