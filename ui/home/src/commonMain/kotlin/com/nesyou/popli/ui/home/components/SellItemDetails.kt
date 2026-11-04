package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.categories_empty
import com.nesyou.popli.resources.categories_load_failed
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.description
import com.nesyou.popli.resources.description_hint
import com.nesyou.popli.resources.fair
import com.nesyou.popli.resources.good
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.item_details
import com.nesyou.popli.resources.item_information
import com.nesyou.popli.resources.item_title
import com.nesyou.popli.resources.item_title_hint
import com.nesyou.popli.resources.like_new
import com.nesyou.popli.resources.new_label
import com.nesyou.popli.resources.retry
import com.nesyou.popli.resources.select_condition
import com.nesyou.popli.resources.used
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ColumnScope.SellItemDetails(state: SellState, onAddPhoto: () -> Unit) {
    SellHeading(
        icon = Res.drawable.ic_package,
        title = Res.string.item_details,
        subtitle = Res.string.item_information
    )

    SellMedia(
        photos = state.photos,
        onAdd = onAddPhoto,
        onRemove = { state.eventSink(SellEvent.RemovePhoto(it)) },
    )

    FieldError(
        validationResult = state.validation.result(field = SellInput.Photos)
    )

    SellField(
        label = Res.string.item_title,
        state = state.textFields.title,
        hint = Res.string.item_title_hint,
        validationResult = state.validation.result(field = SellInput.Title),
        limit = 80,
    )

    SellField(
        label = Res.string.description,
        state = state.textFields.description,
        hint = Res.string.description_hint,
        validationResult = state.validation.result(field = SellInput.Description),
        limit = 500,
        multiline = true,
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        when {
            state.categoriesLoading -> CircularProgressIndicator()
            state.categoriesFailed || state.categories.isEmpty() -> {
                Text(stringResource(if (state.categoriesFailed) Res.string.categories_load_failed else Res.string.categories_empty))
                TextButton(onClick = { state.eventSink(SellEvent.RetryCategories) }) {
                    Text(
                        stringResource(Res.string.retry)
                    )
                }
            }

            else -> SellCategoryPicker(state)
        }

        FieldError(validationResult = state.validation.result(field = SellInput.Category))
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SellPickerField(
            label = stringResource(Res.string.condition),
            value = conditionLabel(state.condition),
            enabled = !state.isPublishing && state.createdListing == null,
            isError = state.validation.result(field = SellInput.Condition)?.isValid == false,
            onClick = { state.eventSink(SellEvent.ShowConditions) },
        )
        FieldError(validationResult = state.validation.result(field = SellInput.Condition))
    }

    SellAttributes(state)
}

@Composable
internal fun conditionLabel(condition: ProductCondition?): String = stringResource(
    when (condition) {
        null -> Res.string.select_condition
        ProductCondition.New -> Res.string.new_label
        ProductCondition.LikeNew -> Res.string.like_new
        ProductCondition.Good -> Res.string.good
        ProductCondition.Fair -> Res.string.fair
        ProductCondition.Used -> Res.string.used
    }
)
