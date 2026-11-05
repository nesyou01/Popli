package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_arrow_forward
import com.nesyou.popli.resources.ic_arrow_up
import com.nesyou.popli.resources.ic_cart
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_heart_filled
import com.nesyou.popli.resources.ic_trophy
import com.nesyou.popli.resources.saved_add_cart
import com.nesyou.popli.resources.saved_bid_again
import com.nesyou.popli.resources.saved_buy_now
import com.nesyou.popli.resources.saved_current_bid
import com.nesyou.popli.resources.saved_ending_soon
import com.nesyou.popli.resources.saved_ends_in
import com.nesyou.popli.resources.saved_in_cart
import com.nesyou.popli.resources.saved_not_winning
import com.nesyou.popli.resources.saved_outbid
import com.nesyou.popli.resources.saved_remove
import com.nesyou.popli.resources.saved_view_auction
import com.nesyou.popli.resources.saved_winning
import com.nesyou.popli.resources.saved_your_bid
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.profile.saved.SavedItem
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedItemCard(
    item: SavedItem,
    onRemove: () -> Unit,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    ListingFrame(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.width(120.dp),
                shape = MaterialTheme.shapes.small,
                color = colors.surfaceContainer,
            ) {
                Box {
                    AsyncImage(
                        model = item.image,
                        contentDescription = item.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        contentScale = ContentScale.Fit,
                    )

                    Surface(
                        onClick = onRemove,
                        modifier = Modifier.padding(6.dp).size(23.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = colors.surface,
                        shadowElevation = 3.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_heart_filled),
                                contentDescription = stringResource(Res.string.saved_remove),
                                tint = colors.error,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }


            Column(
                modifier = Modifier
                    .weight(1F)
                    .padding(vertical = 5.dp)
            ) {
                Text(
                    text = item.name,
                    modifier = Modifier.padding(end = 11.dp),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = item.condition,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(5.dp))

                val label =
                    if (!item.isAuction) Res.string.saved_buy_now else when (item.status) {
                        0 -> Res.string.saved_winning
                        1 -> Res.string.saved_outbid
                        2 -> Res.string.saved_ending_soon
                        else -> Res.string.saved_not_winning
                    }

                val icon = when {
                    !item.isAuction -> Res.drawable.ic_cart
                    item.status == 0 -> Res.drawable.ic_trophy
                    item.status == 1 -> Res.drawable.ic_arrow_up
                    else -> Res.drawable.ic_clock
                }
                val badgeColor = when {
                    !item.isAuction -> colors.primaryContainer
                    item.status == 0 -> Color(0xFFDCFCE7)
                    item.status == 1 -> colors.errorContainer
                    item.status == 2 -> colors.secondaryContainer
                    else -> colors.surfaceContainer
                }
                val badgeContentColor = when {
                    !item.isAuction -> colors.primary
                    item.status == 0 -> Color(0xFF008C45)
                    item.status == 1 -> colors.error
                    item.status == 2 -> colors.onSecondaryContainer
                    else -> colors.onSurfaceVariant
                }

                SavedBadge(
                    text = stringResource(label),
                    icon = icon,
                    color = badgeColor,
                    contentColor = badgeContentColor,
                )


                Spacer(Modifier.height(10.dp))


                if (item.isAuction) {
                    Text(
                        text = stringResource(Res.string.saved_your_bid),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = if (item.isAuction) item.bid else item.price,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (item.isAuction) {
                    SavedBadge(
                        text = stringResource(Res.string.saved_ends_in, item.endsIn),
                        icon = Res.drawable.ic_clock,
                        color = if (item.status == 3) colors.surfaceContainer else colors.errorContainer,
                        contentColor = if (item.status == 3) colors.onSurfaceVariant else colors.error,
                    )

                    Spacer(Modifier.weight(1F))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.saved_current_bid),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = item.price,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Spacer(Modifier.weight(1F))
                }

                Spacer(Modifier.weight(1f))

                val prominent = !item.isAuction || item.status == 1

                val action = when {
                    item.inCart -> Res.string.saved_in_cart
                    !item.isAuction -> Res.string.saved_add_cart
                    item.status == 1 || item.status == 3 -> Res.string.saved_bid_again
                    else -> Res.string.saved_view_auction
                }

                Surface(
                    onClick = onAction,
                    enabled = !item.inCart,
                    modifier = Modifier.height(30.dp),
                    shape = MaterialTheme.shapes.small,
                    color = if (prominent) colors.primary else colors.primaryContainer,
                    contentColor = if (prominent) colors.onPrimary else colors.primary,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .widthIn(min = 115.dp)
                            .padding(horizontal = 10.dp)
                    ) {
                        if (!item.isAuction) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_cart),
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                        }

                        Text(
                            text = stringResource(action),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )

                        if (item.isAuction && (item.status == 0 || item.status == 2)) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                painter = painterResource(Res.drawable.ic_arrow_forward),
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun SavedBadge(
    text: String,
    icon: DrawableResource,
    color: Color,
    contentColor: Color
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(11.dp)
            )

            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}
