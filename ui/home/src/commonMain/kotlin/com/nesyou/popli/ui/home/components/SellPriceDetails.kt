package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auction_details
import com.nesyou.popli.resources.auction_details_hint
import com.nesyou.popli.resources.end_datetime
import com.nesyou.popli.resources.fixed_price
import com.nesyou.popli.resources.fixed_price_hint
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.increment_hint
import com.nesyou.popli.resources.mad
import com.nesyou.popli.resources.minimum_increment
import com.nesyou.popli.resources.price_hint
import com.nesyou.popli.resources.selling_price
import com.nesyou.popli.resources.start_datetime
import com.nesyou.popli.resources.starting_price
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.core.components.AppTextField
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ColumnScope.SellPriceDetails(state: SellState) {
    SellHeading(
        icon = if (state.sellingMethod == SellingMethod.Auction) Res.drawable.ic_gavel else Res.drawable.ic_tag,
        title = if (state.sellingMethod == SellingMethod.Auction) Res.string.auction_details else Res.string.fixed_price,
        subtitle =
            if (state.sellingMethod == SellingMethod.Auction) Res.string.auction_details_hint else Res.string.fixed_price_hint,
    )

    AppTextField(
        label = if (state.sellingMethod == SellingMethod.Auction) Res.string.starting_price else Res.string.selling_price,
        state = state.textFields.price,
        isError = state.validation.result(field = SellInput.Price)?.isValid == false,
        supportingContent = {
            FieldError(validationResult = state.validation.result(field = SellInput.Price))
        },

        hint = Res.string.price_hint,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        trailingIcon = { CurrencySuffix() },
    )

    if (state.sellingMethod == SellingMethod.Auction) {
        AppTextField(
            label = Res.string.minimum_increment,
            state = state.textFields.increment,
            isError = state.validation.result(field = SellInput.Increment)?.isValid == false,
            supportingContent = {
                FieldError(validationResult = state.validation.result(field = SellInput.Increment))
            },

            hint = Res.string.increment_hint,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            trailingIcon = { CurrencySuffix() },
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

@Composable
private fun CurrencySuffix() {
    Text(
        text = stringResource(Res.string.mad),
        modifier = Modifier.padding(horizontal = 12.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
