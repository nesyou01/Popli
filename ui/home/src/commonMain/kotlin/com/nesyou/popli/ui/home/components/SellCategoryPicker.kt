package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.category
import com.nesyou.popli.resources.select_category
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellCategoryPicker(state: SellState) {
    SellPickerField(
        label = stringResource(Res.string.category),
        value = state.category.ifEmpty { stringResource(Res.string.select_category) },
        enabled = !state.isPublishing && state.createdListing == null,
        isError = state.validation.result(field = SellInput.Category)?.isValid == false,
        onClick = { state.eventSink(SellEvent.ShowCategories) },
    )
}
