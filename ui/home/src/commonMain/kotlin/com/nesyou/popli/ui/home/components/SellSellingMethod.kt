package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.method_notice
import com.nesyou.popli.resources.selling_method
import com.nesyou.popli.resources.selling_method_hint
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun SellSellingMethod(state: SellState) {
    SellHeading(
        icon = Res.drawable.ic_tag,
        title = Res.string.selling_method,
        subtitle = Res.string.selling_method_hint,
    )

    SellMethod(
        auction = false,
        selected = !state.auction,
        onClick = { state.eventSink(SellEvent.AuctionChanged(false)) },
    )

    SellMethod(
        auction = true,
        selected = state.auction,
        onClick = { state.eventSink(SellEvent.AuctionChanged(true)) },
    )

    SellNotice(
        text = Res.string.method_notice
    )
}
