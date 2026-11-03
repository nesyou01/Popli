package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.morocco
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun SellDeliveryDetails(state: SellState) {
    SellDelivery(
        shipping = state.shipping,
        weight = state.textFields.weight,
        dimensions = state.textFields.dimensions,
        weightValidation = state.validation.result(field = SellInput.Weight),
        dimensionsValidation = state.validation.result(field = SellInput.Dimensions),


        region = org.jetbrains.compose.resources.stringResource(com.nesyou.popli.resources.Res.string.morocco),
        onShippingChange = { state.eventSink(SellEvent.ShippingChanged(it)) },
        onRegionChange = {},
    )
}
