package com.nesyou.popli.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.delivery_options
import com.nesyou.popli.resources.delivery_options_hint
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.ic_users
import com.nesyou.popli.resources.local_pickup
import com.nesyou.popli.resources.local_pickup_hint
import com.nesyou.popli.resources.pickup_notice
import com.nesyou.popli.resources.ship_item
import com.nesyou.popli.resources.ship_item_hint
import com.nesyou.popli.resources.shipping_cost_notice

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
    AnimatedVisibility(
        visible = shipping,
        enter = expandVertically(animationSpec = tween(240)) + fadeIn(animationSpec = tween(180)),
        exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(animationSpec = tween(140)),
    ) {
        SellPackageDetails(
            weight = weight,
            dimensions = dimensions,
            region = region,
            onWeightChange = onWeightChange,
            onDimensionsChange = onDimensionsChange,
            onRegionChange = onRegionChange,
        )
    }

    SellNotice(text = if (shipping) Res.string.shipping_cost_notice else Res.string.pickup_notice)
}
