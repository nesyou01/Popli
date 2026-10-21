package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.bids
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.favorites
import com.nesyou.popli.resources.ic_eye
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_more_vertical
import com.nesyou.popli.resources.more_options
import com.nesyou.popli.resources.sold
import com.nesyou.popli.resources.viewer_count
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileListingCard(
    listing: ProfileListing,
    favorite: Boolean,
    onFavorite: () -> Unit,
    onMore: () -> Unit,
    favoriteEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box {
            AsyncImage(
                model = listing.imageUrl,
                contentDescription = listing.title,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.35f)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            )
            IconToggleButton(
                checked = favorite,
                enabled = favoriteEnabled,
                onCheckedChange = { onFavorite() },
                modifier = Modifier.align(Alignment.TopEnd).size(36.dp)
            ) {
                IconLabel(
                    icon = Res.drawable.ic_heart,
                    label = Res.string.favorite,
                    tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                )
            }
        }

        Column(
            modifier = Modifier.padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatBid(minor = listing.currentBidMinor, currency = listing.currency),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMore, modifier = Modifier.size(24.dp)) {
                    IconLabel(
                        icon = Res.drawable.ic_more_vertical,
                        label = Res.string.more_options,
                        size = 16.dp
                    )
                }
            }
            if (listing.status == "sold") {
                Text(
                    text = stringResource(Res.string.sold),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = listing.title,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ListingMetric(
                    icon = Res.drawable.ic_eye,
                    value = listing.viewCount,
                    label = Res.string.viewer_count
                )
                ListingMetric(
                    icon = Res.drawable.ic_heart,
                    value = listing.favoriteCount,
                    label = Res.string.favorites
                )
                ListingMetric(
                    icon = Res.drawable.ic_gavel,
                    value = listing.bidCount,
                    label = Res.string.bids
                )
            }
        }
    }
}

@Composable
private fun ListingMetric(icon: DrawableResource, value: Long, label: StringResource) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        IconLabel(
            icon = icon,
            label = label,
            size = 10.dp,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
