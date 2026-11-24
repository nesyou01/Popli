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
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.domain.favorites.models.FavoriteOffer
import com.nesyou.popli.domain.favorites.models.FavoriteType
import com.nesyou.popli.domain.user.models.MyBid
import com.nesyou.popli.domain.user.models.ProfileListing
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
import com.nesyou.popli.resources.saved_ended
import com.nesyou.popli.resources.saved_ending_soon
import com.nesyou.popli.resources.saved_ends_in
import com.nesyou.popli.resources.saved_lost
import com.nesyou.popli.resources.saved_not_winning
import com.nesyou.popli.resources.saved_outbid
import com.nesyou.popli.resources.saved_remove
import com.nesyou.popli.resources.saved_unavailable
import com.nesyou.popli.resources.saved_view_auction
import com.nesyou.popli.resources.saved_winning
import com.nesyou.popli.resources.saved_won
import com.nesyou.popli.resources.saved_your_bid
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.common.components.remainingTime
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ListingSummaryCard(
    item: Favorite,
    onRemove: (() -> Unit)?,
    onAction: () -> Unit,
    isRemoving: Boolean,
    modifier: Modifier = Modifier,
) {
    ListingSummaryCardContent(
        item = ListingSummary(
            title = item.title,
            imageUrl = item.imageUrl,
            attributes = item.attributes,
            conditionLabel = item.conditionLabel,
            priceMinor = item.priceMinor,
            currency = item.currency,
            isAuction = item.type == FavoriteType.Auction,
            isEndingSoon = item.isEndingSoon,
            canView = item.canView,
            auction = item.auction?.let {
                ListingAuction(
                    status = it.status,
                    endsAt = it.endsAt,
                    myBidMinor = it.myBidMinor,
                    bidStatus = it.bidStatus,
                    canBid = it.canBid,
                )
            },
            offer = item.offer,
        ),
        onRemove = onRemove,
        onAction = onAction,
        isRemoving = isRemoving,
        modifier = modifier,
    )
}

@Composable
internal fun ListingSummaryCard(
    item: ProfileListing,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListingSummaryCardContent(
        item = ListingSummary(
            title = item.title,
            imageUrl = item.imageUrl,
            attributes = emptyMap(),
            conditionLabel = null,
            priceMinor = item.currentBidMinor,
            currency = item.currency,
            isAuction = true,
            isEndingSoon = false,
            canView = true,
            auction = ListingAuction(
                status = item.status,
                endsAt = item.endsAt,
                myBidMinor = item.myBidMinor,
                bidStatus = item.bidStatus,
                canBid = false,
            ),
            offer = null,
        ),
        onRemove = null,
        onAction = onAction,
        isRemoving = false,
        modifier = modifier,
    )
}

@Composable
internal fun ListingSummaryCard(
    item: MyBid,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListingSummaryCardContent(
        item = ListingSummary(
            title = item.title,
            imageUrl = item.imageUrl,
            attributes = emptyMap(),
            conditionLabel = null,
            priceMinor = item.currentBidMinor,
            currency = item.currency,
            isAuction = true,
            isEndingSoon = false,
            canView = true,
            auction = ListingAuction(
                status = item.auctionStatus,
                endsAt = item.endsAt,
                myBidMinor = item.myBidMinor,
                bidStatus = item.bidStatus,
                canBid = false,
            ),
            offer = null,
        ),
        onRemove = null,
        onAction = onAction,
        isRemoving = false,
        modifier = modifier,
    )
}

private data class ListingAuction(
    val status: String,
    val endsAt: String?,
    val myBidMinor: Long?,
    val bidStatus: String?,
    val canBid: Boolean,
)

private data class ListingSummary(
    val title: String,
    val imageUrl: String?,
    val attributes: Map<String, String>,
    val conditionLabel: String?,
    val priceMinor: Long?,
    val currency: String?,
    val isAuction: Boolean,
    val isEndingSoon: Boolean,
    val canView: Boolean,
    val auction: ListingAuction?,
    val offer: FavoriteOffer?,
)

@Composable
private fun ListingSummaryCardContent(
    item: ListingSummary,
    onRemove: (() -> Unit)?,
    onAction: () -> Unit,
    isRemoving: Boolean,
    modifier: Modifier,
) {
    val isAuction = item.isAuction
    val auction = item.auction
    val status = when {
        auction?.bidStatus == "winning" -> 0
        auction?.bidStatus == "outbid" -> 1
        item.isEndingSoon -> 2
        else -> 3
    }
    val price =
        item.priceMinor?.let { formatBid(minor = it, currency = item.currency.orEmpty()) }.orEmpty()
    val bid = auction?.myBidMinor?.let { formatBid(minor = it, currency = item.currency.orEmpty()) }
        .orEmpty()
    val endsIn = if (isAuction) remainingTime(endsAt = auction?.endsAt.orEmpty()) else null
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
                        model = item.imageUrl,
                        contentDescription = item.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        contentScale = ContentScale.Fit,
                    )

                    if (onRemove != null) {
                        Surface(
                            onClick = onRemove,
                            enabled = !isRemoving,
                            modifier = Modifier.padding(6.dp).size(26.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = colors.surface,
                            shadowElevation = 3.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_heart_filled),
                                    contentDescription = stringResource(Res.string.saved_remove),
                                    tint = colors.error,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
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
                    text = item.title,
                    modifier = Modifier.padding(end = 11.dp),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )

                if (item.attributes.isNotEmpty()) {
                    Text(
                        text = item.attributes.values.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        fontWeight = FontWeight.Medium,
                    )
                }

                item.conditionLabel?.let { conditionLabel ->
                    Text(
                        text = conditionLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        fontWeight = FontWeight.Medium,
                    )
                }

                Spacer(Modifier.height(5.dp))

                val label =
                    when {
                        !isAuction && item.offer?.isInStock != true -> Res.string.saved_unavailable
                        !isAuction -> Res.string.saved_buy_now
                        auction?.bidStatus == "won" -> Res.string.saved_won
                        auction?.bidStatus == "lost" -> Res.string.saved_lost
                        auction?.status == "cancelled" -> Res.string.saved_unavailable
                        auction?.status == "sold" || auction?.status == "unsold" ||
                                auction?.bidStatus == "ended" -> Res.string.saved_ended

                        status == 0 -> Res.string.saved_winning
                        status == 1 -> Res.string.saved_outbid
                        status == 2 -> Res.string.saved_ending_soon
                        else -> Res.string.saved_not_winning
                    }

                val icon = when {
                    !isAuction -> Res.drawable.ic_cart
                    status == 0 -> Res.drawable.ic_trophy
                    status == 1 -> Res.drawable.ic_arrow_up
                    else -> Res.drawable.ic_clock
                }
                val badgeColor = when {
                    !isAuction -> colors.primaryContainer
                    status == 0 -> Color(0xFFDCFCE7)
                    status == 1 -> colors.errorContainer
                    status == 2 -> colors.secondaryContainer
                    else -> colors.surfaceContainer
                }
                val badgeContentColor = when {
                    !isAuction -> colors.primary
                    status == 0 -> Color(0xFF008C45)
                    status == 1 -> colors.error
                    status == 2 -> colors.onSecondaryContainer
                    else -> colors.onSurfaceVariant
                }

                SavedBadge(
                    text = stringResource(label),
                    icon = icon,
                    color = badgeColor,
                    contentColor = badgeContentColor,
                )


                Spacer(Modifier.height(10.dp))


                if (isAuction && auction?.myBidMinor != null) {
                    Text(
                        text = stringResource(Res.string.saved_your_bid),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = if (isAuction && auction?.myBidMinor != null) bid else price,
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
                if (isAuction) {
                    if (endsIn != null && auction?.status == "active") SavedBadge(
                        text = stringResource(Res.string.saved_ends_in, endsIn),
                        icon = Res.drawable.ic_clock,
                        color = if (status == 3) colors.surfaceContainer else colors.errorContainer,
                        contentColor = if (status == 3) colors.onSurfaceVariant else colors.error,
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
                            text = price,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Spacer(Modifier.weight(1F))
                }

                Spacer(Modifier.weight(1f))

                val prominent = !isAuction || status == 1

                val action = when {
                    !isAuction -> Res.string.saved_add_cart
                    auction?.canBid == true && (status == 1 || status == 3) -> Res.string.saved_bid_again
                    else -> Res.string.saved_view_auction
                }

                Surface(
                    onClick = onAction,
                    enabled = item.canView && (isAuction || item.offer?.canPurchase == true),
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
                        if (!isAuction) {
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

                        if (isAuction && (status == 0 || status == 2)) {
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
