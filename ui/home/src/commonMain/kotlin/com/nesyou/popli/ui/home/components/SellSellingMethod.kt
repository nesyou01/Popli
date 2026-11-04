package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.method_notice
import com.nesyou.popli.resources.selling_method
import com.nesyou.popli.resources.selling_method_hint
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun ColumnScope.SellSellingMethod(state: SellState) {
    SellHeading(
        icon = Res.drawable.ic_tag,
        title = Res.string.selling_method,
        subtitle = Res.string.selling_method_hint,
    )

    SellMethod(
        auction = false,
        selected = state.sellingMethod == SellingMethod.FixedPrice,
        onClick = { state.eventSink(SellEvent.SellingMethodChanged(SellingMethod.FixedPrice)) },
    )

    SellMethod(
        auction = true,
        selected = state.sellingMethod == SellingMethod.Auction,
        onClick = { state.eventSink(SellEvent.SellingMethodChanged(SellingMethod.Auction)) },
    )

    FieldError(validationResult = state.validation.result(field = SellInput.SellingMethod))

    SellNotice(
        text = Res.string.method_notice
    )
}
