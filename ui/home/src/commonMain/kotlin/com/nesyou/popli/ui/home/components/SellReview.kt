package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auction
import com.nesyou.popli.resources.category
import com.nesyou.popli.resources.centimeters
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.delivery_options
import com.nesyou.popli.resources.ends_at
import com.nesyou.popli.resources.fixed_price
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.kilograms
import com.nesyou.popli.resources.local_pickup
import com.nesyou.popli.resources.minimum_increment
import com.nesyou.popli.resources.package_details
import com.nesyou.popli.resources.selling_price
import com.nesyou.popli.resources.ship_item
import com.nesyou.popli.resources.shipping_region
import com.nesyou.popli.resources.starting_price
import com.nesyou.popli.resources.starts_at
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellReview(
    title: String,
    coverPhoto: ByteArray?,
    category: String,
    condition: String,
    auction: Boolean,
    price: String,
    increment: String,
    start: Long,
    end: Long,
    shipping: Boolean,
    weight: String,
    dimensions: String,
    region: String,
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AsyncImage(
                    model = coverPhoto,
                    modifier = Modifier.size(100.dp).clip(MaterialTheme.shapes.small),
                    contentDescription = title,
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    SuggestionChip(
                        onClick = {},
                        label = {
                            Text(
                                stringResource(
                                    if (auction) Res.string.auction else Res.string.fixed_price
                                )
                            )
                        },
                        icon = {
                            Icon(
                                painter =
                                    painterResource(
                                        if (auction) Res.drawable.ic_gavel else Res.drawable.ic_tag
                                    ),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }
            }
            ReviewLine(
                icon = Res.drawable.ic_package,
                label = Res.string.category,
                value = category,
            )
            ReviewLine(
                icon = Res.drawable.ic_package,
                label = Res.string.condition,
                value = condition,
            )
            ReviewLine(
                icon = Res.drawable.ic_tag,
                label = if (auction) Res.string.starting_price else Res.string.selling_price,
                value = "$price MAD",
            )
            ReviewLine(
                icon = Res.drawable.ic_truck,
                label = Res.string.delivery_options,
                value =
                    stringResource(if (shipping) Res.string.ship_item else Res.string.local_pickup),
            )
            if (shipping) {
                ReviewLine(
                    icon = Res.drawable.ic_package,
                    label = Res.string.package_details,
                    value =
                        "$weight ${stringResource(Res.string.kilograms)} · $dimensions ${stringResource(Res.string.centimeters)}",
                )
                ReviewLine(
                    icon = Res.drawable.ic_map_pin,
                    label = Res.string.shipping_region,
                    value = region,
                )
            }
            if (auction) {
                ReviewLine(
                    icon = Res.drawable.ic_gavel,
                    label = Res.string.minimum_increment,
                    value = "$increment MAD",
                )
                ReviewLine(
                    icon = Res.drawable.ic_clock,
                    label = Res.string.starts_at,
                    value = sellDateText(start),
                )
                ReviewLine(
                    icon = Res.drawable.ic_clock,
                    label = Res.string.ends_at,
                    value = sellDateText(end),
                )
            }
        }
    }
}

@Composable
private fun ReviewLine(icon: DrawableResource, label: StringResource, value: String) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(label),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodySmall)
    }
}
