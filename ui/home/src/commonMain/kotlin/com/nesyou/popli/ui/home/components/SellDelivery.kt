package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.centimeters
import com.nesyou.popli.resources.delivery_options
import com.nesyou.popli.resources.delivery_options_hint
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.ic_users
import com.nesyou.popli.resources.kilograms
import com.nesyou.popli.resources.local_pickup
import com.nesyou.popli.resources.local_pickup_hint
import com.nesyou.popli.resources.morocco
import com.nesyou.popli.resources.package_details
import com.nesyou.popli.resources.package_details_hint
import com.nesyou.popli.resources.package_dimensions
import com.nesyou.popli.resources.package_weight
import com.nesyou.popli.resources.pickup_notice
import com.nesyou.popli.resources.ship_item
import com.nesyou.popli.resources.ship_item_hint
import com.nesyou.popli.resources.shipping_cost_notice
import com.nesyou.popli.resources.shipping_region
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellDelivery(
    shipping: Boolean,
    weight: String,
    dimensions: String,
    region: String,
    onShippingChange: (Boolean) -> Unit,
    onWeightChange: (String) -> Unit,
    onDimensionsChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
) {
    SellHeading(
        icon = Res.drawable.ic_truck,
        title = Res.string.delivery_options,
        subtitle = Res.string.delivery_options_hint,
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SellChoice(
            icon = Res.drawable.ic_truck,
            title = Res.string.ship_item,
            subtitle = Res.string.ship_item_hint,
            selected = shipping,
            onClick = { onShippingChange(true) },
        )
        SellChoice(
            icon = Res.drawable.ic_users,
            title = Res.string.local_pickup,
            subtitle = Res.string.local_pickup_hint,
            selected = !shipping,
            onClick = { onShippingChange(false) },
        )
    }
    if (shipping) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .25f),
        ) {
            Column {
                Column(Modifier.padding(16.dp)) {
                    SellHeading(
                        icon = Res.drawable.ic_package,
                        title = Res.string.package_details,
                        subtitle = Res.string.package_details_hint,
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(Modifier.weight(.9f)) {
                                SellField(
                                    label = Res.string.package_weight,
                                    value = weight,
                                    onValueChange = onWeightChange,
                                    unit = Res.string.kilograms,
                                )
                            }
                            Column(Modifier.weight(1.1f)) {
                                SellField(
                                    label = Res.string.package_dimensions,
                                    value = dimensions,
                                    onValueChange = onDimensionsChange,
                                    unit = Res.string.centimeters,
                                )
                            }
                        }
                        SellDropdown(
                            label = Res.string.shipping_region,
                            value = region,
                            options = listOf(stringResource(Res.string.morocco)),
                            onSelect = onRegionChange,
                            icon = Res.drawable.ic_map_pin,
                        )
                    }
                }
            }
        }
    }
    SellNotice(text = if (shipping) Res.string.shipping_cost_notice else Res.string.pickup_notice)
}
