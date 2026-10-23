package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bid_count
import com.nesyou.popli.resources.currency_mad
import com.nesyou.popli.resources.days_left
import com.nesyou.popli.resources.ends_in
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.live
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.sneaker_reel
import com.nesyou.popli.ui.browse.AuctionListing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionListingCard(auction: AuctionListing, modifier: Modifier = Modifier) {
    var favorite by rememberSaveable(auction.id) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box {
            Image(
                painter = painterResource(Res.drawable.sneaker_reel),
                contentDescription = auction.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.55f)
            )
            if (auction.id == 1 || auction.isNew) {
                Surface(
                    modifier = Modifier.padding(8.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (auction.isNew) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = stringResource(if (auction.isNew) Res.string.new_label else Res.string.live),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            IconToggleButton(
                checked = favorite,
                onCheckedChange = { favorite = it },
                modifier = Modifier.align(Alignment.TopEnd),
                colors = IconButtonDefaults.iconToggleButtonColors(
                    contentColor = MaterialTheme.colorScheme.surface,
                    checkedContentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(painter = painterResource(Res.drawable.ic_heart), contentDescription = stringResource(Res.string.favorite))
            }
        }
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.currency_mad, auction.price.toString()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = auction.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AuctionMeta(icon = Res.drawable.ic_gavel, text = stringResource(Res.string.bid_count, auction.bids))
                AuctionMeta(
                    icon = Res.drawable.ic_clock,
                    text = auction.time?.let { stringResource(Res.string.ends_in, it) }
                        ?: stringResource(Res.string.days_left, auction.days),
                    urgent = auction.time != null
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Icon(painter = painterResource(Res.drawable.ic_profile), contentDescription = null, modifier = Modifier.padding(5.dp).size(16.dp))
                }
                Text(text = auction.seller, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun AuctionMeta(icon: DrawableResource, text: String, urgent: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        val color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        Icon(painter = painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
        Text(text = text, color = color, style = MaterialTheme.typography.labelSmall)
    }
}
