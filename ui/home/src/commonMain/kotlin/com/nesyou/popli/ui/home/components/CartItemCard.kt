package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.cart.models.CartItem
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.decrease_item_quantity
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_minus
import com.nesyou.popli.resources.ic_trash
import com.nesyou.popli.resources.increase_item_quantity
import com.nesyou.popli.resources.remove_item
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.home.cart.CartEvent
import com.nesyou.popli.ui.home.cart.canIncrease
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CartItemCard(
    item: CartItem,
    onEvent: (CartEvent) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    ListingFrame(
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(8.dp).heightIn(min = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.width(104.dp).height(112.dp),
                shape = MaterialTheme.shapes.medium,
                color = colors.surfaceContainer,
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    contentScale = ContentScale.Fit,
                )
            }

            Column(
                modifier = Modifier.weight(1f).padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.variantName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    CartCircleButton(
                        icon = Res.drawable.ic_trash,
                        label = stringResource(Res.string.remove_item, item.title),
                        onClick = { onEvent(CartEvent.Remove(item)) },
                        enabled = enabled,
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatBid(minor = item.unitPriceMinor, currency = item.currency),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(width = 1.dp, color = colors.primaryContainer),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onEvent(CartEvent.Decrease(item)) },
                                enabled = enabled && item.quantity > 1,
                                modifier = Modifier.size(32.dp),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = colors.primaryContainer,
                                    contentColor = colors.primary,
                                    disabledContainerColor = colors.primaryContainer,
                                    disabledContentColor = colors.primary.copy(alpha = .45f),
                                ),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_minus),
                                    contentDescription = stringResource(
                                        Res.string.decrease_item_quantity,
                                        item.title
                                    ),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = item.quantity.toString(),
                                modifier = Modifier.padding(horizontal = 10.dp),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            IconButton(
                                onClick = { onEvent(CartEvent.Increase(item)) },
                                enabled = enabled && item.canIncrease,
                                modifier = Modifier.size(32.dp),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = colors.primaryContainer,
                                    contentColor = colors.primary,
                                ),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_add),
                                    contentDescription = stringResource(
                                        Res.string.increase_item_quantity,
                                        item.title
                                    ),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CartCircleButton(
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    overlay: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme

    IconButton(
        onClick = onClick,
        modifier = modifier.size(32.dp),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (overlay) colors.surface else colors.primaryContainer.copy(alpha = .6f),
            contentColor = if (selected) colors.primary else colors.onSurfaceVariant,
        ),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            modifier = Modifier.size(18.dp),
        )
    }
}
