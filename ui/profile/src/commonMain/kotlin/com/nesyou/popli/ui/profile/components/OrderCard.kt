package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.delivered_on
import com.nesyou.popli.resources.delivery_updates_pending
import com.nesyou.popli.resources.estimated_delivery
import com.nesyou.popli.resources.ic_arrow_forward
import com.nesyou.popli.resources.ic_check_circle
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_shopping_bag
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.ic_x
import com.nesyou.popli.resources.order_number
import com.nesyou.popli.resources.order_total
import com.nesyou.popli.resources.placed_on
import com.nesyou.popli.resources.quantity_count
import com.nesyou.popli.resources.sold_by
import com.nesyou.popli.resources.view_details
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.core.theme.SuccessGreen
import com.nesyou.popli.ui.core.theme.SuccessGreenContainer
import com.nesyou.popli.ui.profile.orders.OrderStatus
import com.nesyou.popli.ui.profile.orders.OrderSummary
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OrderCard(
    order: OrderSummary,
    onDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = colors.surface,
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.12f)),
        shadowElevation = 0.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primaryContainer.copy(alpha = 0.35f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = colors.primaryContainer,
                    contentColor = colors.primary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_shopping_bag),
                            contentDescription = null,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.order_number, order.id),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (order.placedDate != null) {
                        Text(
                            text = stringResource(Res.string.placed_on, order.placedDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                OrderStatusBadge(status = order.status, label = order.statusLabel)
            }
            HorizontalDivider(color = colors.primary.copy(alpha = 0.04f))
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(84.dp),
                    shape = MaterialTheme.shapes.small,
                    color = colors.surfaceContainer,
                ) {
                    AsyncImage(
                        model = order.imageUrl,
                        contentDescription = order.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.padding(5.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (order.variant.isNotBlank()) {
                        Text(
                            text = order.variant,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (order.seller.isNotBlank()) {
                        Text(
                            text = stringResource(Res.string.sold_by, order.seller),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.quantity_count, order.quantity),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )

                        VerticalDivider(
                            modifier = Modifier.height(24.dp),
                            color = colors.primary.copy(alpha = 0.12f),
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(Res.string.order_total),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                text = formatBid(
                                    minor = order.totalMinor,
                                    currency = order.currency
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            OrderDeliveryFooter(
                order = order,
                onDetails = onDetails,
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
            )
        }
    }
}

@Composable
private fun OrderDeliveryFooter(
    order: OrderSummary,
    onDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val delivered = order.status == OrderStatus.Delivered

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.primaryContainer,
                            colors.primaryContainer.copy(alpha = 0.55f),
                        )
                    )
                )
                .padding(start = 14.dp, top = 7.dp, bottom = 7.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painter = painterResource(if (delivered) Res.drawable.ic_check_circle else Res.drawable.ic_truck),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(21.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                if (order.deliveryDate == null) {
                    Text(
                        text = if (order.status == OrderStatus.Cancelled) order.statusLabel else stringResource(Res.string.delivery_updates_pending),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                } else if (delivered) {
                    Text(
                        text = stringResource(Res.string.delivered_on, order.deliveryDate),
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.estimated_delivery),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = order.deliveryDate,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Surface(
                onClick = onDetails,
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.primary.copy(alpha = 0.07f),
                contentColor = colors.primary,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.view_details),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_forward),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun OrderStatusBadge(
    status: OrderStatus,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val icon = when (status) {
        OrderStatus.PendingPayment -> Res.drawable.ic_clock
        OrderStatus.Processing, OrderStatus.Unknown -> Res.drawable.ic_package
        OrderStatus.Shipped -> Res.drawable.ic_truck
        OrderStatus.Delivered -> Res.drawable.ic_check_circle
        OrderStatus.Cancelled -> Res.drawable.ic_x
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = when (status) {
            OrderStatus.PendingPayment, OrderStatus.Processing, OrderStatus.Unknown -> colors.surfaceContainer
            OrderStatus.Shipped -> colors.primary.copy(alpha = 0.08f)
            OrderStatus.Delivered -> SuccessGreenContainer
            OrderStatus.Cancelled -> colors.errorContainer
        },
        contentColor = when (status) {
            OrderStatus.PendingPayment, OrderStatus.Processing, OrderStatus.Unknown -> colors.onSurfaceVariant
            OrderStatus.Shipped -> colors.primary
            OrderStatus.Delivered -> SuccessGreen
            OrderStatus.Cancelled -> colors.onErrorContainer
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(15.dp),
            )
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
