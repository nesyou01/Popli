package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun SellDeliveryDetails(state: SellState) {
    SellDelivery(
        shipping = state.shipping,
        weight = state.weight,
        dimensions = state.dimensions,
        region = state.region,
        onShippingChange = { state.eventSink(SellEvent.ShippingChanged(it)) },
        onWeightChange = { state.eventSink(SellEvent.WeightChanged(it)) },
        onDimensionsChange = { state.eventSink(SellEvent.DimensionsChanged(it)) },
        onRegionChange = { state.eventSink(SellEvent.RegionChanged(it)) },
    )
}
