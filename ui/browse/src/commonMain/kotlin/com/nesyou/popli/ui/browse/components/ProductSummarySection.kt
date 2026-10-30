package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.add_to_cart
import com.nesyou.popli.resources.authentic
import com.nesyou.popli.resources.buy_now
import com.nesyou.popli.resources.buyer_protection
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.decrease_quantity
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.ic_star
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.in_stock
import com.nesyou.popli.resources.increase_quantity
import com.nesyou.popli.resources.new_with_box
import com.nesyou.popli.resources.product_metadata
import com.nesyou.popli.resources.product_price
import com.nesyou.popli.resources.product_rating
import com.nesyou.popli.resources.product_title
import com.nesyou.popli.resources.quantity
import com.nesyou.popli.resources.secure_payment
import com.nesyou.popli.resources.shipping_city
import com.nesyou.popli.resources.ships_from
import com.nesyou.popli.resources.size_eu
import com.nesyou.popli.resources.size_guide
import com.nesyou.popli.resources.stock_remaining
import com.nesyou.popli.resources.verified_by_popli
import com.nesyou.popli.ui.browse.product.ProductDetailsEvent
import com.nesyou.popli.ui.browse.product.ProductDetailsState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProductSummarySection(
    state: ProductDetailsState,
    onPurchase: () -> Unit,
    onSizeGuide: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val decreaseLabel = stringResource(Res.string.decrease_quantity)
    DetailSection(spaceBetween = 12.dp) {
        Text(
            text = stringResource(Res.string.product_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        DetailCaption(text = stringResource(Res.string.product_metadata, state.selectedSize))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DetailIcon(resource = Res.drawable.ic_star)
            DetailCaption(text = stringResource(Res.string.product_rating))
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.product_price),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Surface(shape = MaterialTheme.shapes.small, color = colors.tertiaryContainer) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(Res.string.in_stock), style = MaterialTheme.typography.labelMedium, color = colors.onTertiaryContainer)
                    Text(text = stringResource(Res.string.stock_remaining, 3), style = MaterialTheme.typography.labelSmall, color = colors.onTertiaryContainer)
                }
            }
        }
        DetailHeading(text = stringResource(Res.string.size_eu), action = stringResource(Res.string.size_guide), onClick = onSizeGuide)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(6) { index ->
                val size = index + 40
                val selected = size == state.selectedSize
                Surface(
                    onClick = { state.eventSink(ProductDetailsEvent.SelectSize(size)) },
                    shape = MaterialTheme.shapes.small,
                    color = if (selected) colors.primaryContainer else colors.surface,
                    contentColor = if (selected) colors.primary else colors.onSurface,
                    border = BorderStroke(width = 1.dp, color = if (selected) colors.primary else colors.outlineVariant),
                    modifier = Modifier.size(width = 54.dp, height = 40.dp).semantics { this.selected = selected },
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Text(text = size.toString(), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(Res.string.quantity), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        enabled = state.quantity > 1,
                        modifier = Modifier.semantics { contentDescription = decreaseLabel },
                        onClick = { state.eventSink(ProductDetailsEvent.ChangeQuantity(state.quantity - 1)) },
                    ) {
                        Text(text = "−", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(text = state.quantity.toString(), modifier = Modifier.padding(horizontal = 16.dp))
                    IconButton(
                        enabled = state.quantity < 3,
                        onClick = { state.eventSink(ProductDetailsEvent.ChangeQuantity(state.quantity + 1)) },
                    ) {
                        DetailIcon(resource = Res.drawable.ic_add, description = stringResource(Res.string.increase_quantity))
                    }
                }
            }
        }
        DetailBidButton(onClick = onPurchase) { Text(text = stringResource(Res.string.add_to_cart)) }
        FilledTonalButton(
            onClick = onPurchase,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = MaterialTheme.shapes.small,
        ) { Text(text = stringResource(Res.string.buy_now)) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ProductTrustBadge(icon = Res.drawable.ic_shield_check, title = Res.string.authentic, caption = Res.string.verified_by_popli, modifier = Modifier.weight(1f))
            ProductTrustBadge(icon = Res.drawable.ic_truck, title = Res.string.ships_from, caption = Res.string.shipping_city, modifier = Modifier.weight(1f))
            ProductTrustBadge(icon = Res.drawable.ic_shield_check, title = Res.string.buyer_protection, caption = Res.string.secure_payment, modifier = Modifier.weight(1f))
            ProductTrustBadge(icon = Res.drawable.ic_package, title = Res.string.condition, caption = Res.string.new_with_box, modifier = Modifier.weight(1f))
        }
    }
}
