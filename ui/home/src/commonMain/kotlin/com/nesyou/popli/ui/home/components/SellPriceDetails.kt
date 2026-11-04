package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auction_details
import com.nesyou.popli.resources.auction_details_hint
import com.nesyou.popli.resources.end_datetime
import com.nesyou.popli.resources.fixed_price
import com.nesyou.popli.resources.fixed_price_hint
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.increment_hint
import com.nesyou.popli.resources.minimum_increment
import com.nesyou.popli.resources.price_hint
import com.nesyou.popli.resources.selling_price
import com.nesyou.popli.resources.start_datetime
import com.nesyou.popli.resources.starting_price
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun ColumnScope.SellPriceDetails(state: SellState) {
    SellHeading(
        icon = if (state.auction) Res.drawable.ic_gavel else Res.drawable.ic_tag,
        title = if (state.auction) Res.string.auction_details else Res.string.fixed_price,
        subtitle =
            if (state.auction) Res.string.auction_details_hint else Res.string.fixed_price_hint,
    )

    SellField(
        label = if (state.auction) Res.string.starting_price else Res.string.selling_price,
        state = state.textFields.price,
        validationResult = state.validation.result(field = SellInput.Price),

        hint = Res.string.price_hint,
        money = true,
    )

    if (state.auction) {
        SellField(
            label = Res.string.minimum_increment,
            state = state.textFields.increment,
            validationResult = state.validation.result(field = SellInput.Increment),

            hint = Res.string.increment_hint,
            money = true,
        )
        SellDate(
            label = Res.string.start_datetime,
            value = state.start,
            onSelect = { state.eventSink(SellEvent.StartChanged(it)) },
        )
        FieldError(validationResult = state.validation.result(field = SellInput.Start))
        SellDate(
            label = Res.string.end_datetime,
            value = state.end,
            onSelect = { state.eventSink(SellEvent.EndChanged(it)) },
        )
        FieldError(validationResult = state.validation.result(field = SellInput.End))
        SellDuration(days = ((state.end - state.start) / 86400000).toInt())
    }
}
