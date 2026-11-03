package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.attribute_hint
import com.nesyou.popli.resources.category
import com.nesyou.popli.resources.decimal_hint
import com.nesyou.popli.resources.integer_hint
import com.nesyou.popli.resources.select_category
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState
import com.nesyou.popli.ui.home.sell.isValidValue
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellCategoryDropdown(state: SellState) {
    SellDropdownOptions(
        label = stringResource(Res.string.category),
        value = state.category.ifEmpty { stringResource(Res.string.select_category) },
        options = state.categories.map { it.id to it.name },
        onSelect = { state.eventSink(SellEvent.CategoryChanged(it)) },
    )
}

@Composable
internal fun SellAttributes(state: SellState) {
    state.selectedCategory?.attributes?.forEach { definition ->
        val field = state.textFields.attributes[definition.key] ?: return@forEach
        val value = field.text.toString()
        val label = definition.label + if (definition.isRequired) " *" else ""
        if (definition.type == "select") {
            SellDropdownOptions(
                label = label, value = value,
                options = (if (definition.isRequired) definition.options else listOf("") + definition.options).map { it to it },
                onSelect = { state.eventSink(SellEvent.AttributeChanged(definition.key, it)) },
            )
        } else {
            OutlinedTextField(
                state = field,
                inputTransformation = InputTransformation.maxLength(255),
                label = { Text(label) },
                placeholder = {
                    Text(
                        text = when (definition.type) {
                            "integer" -> stringResource(Res.string.integer_hint)
                            "decimal" -> stringResource(Res.string.decimal_hint)
                            else -> stringResource(Res.string.attribute_hint, definition.label)
                        },
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = value.isNotEmpty() && !definition.isValidValue(value),
                keyboardOptions = KeyboardOptions(keyboardType = when (definition.type) {
                    "integer" -> KeyboardType.Number
                    "decimal" -> KeyboardType.Decimal
                    else -> KeyboardType.Text
                }),
                shape = MaterialTheme.shapes.small,
            )
        }
    }
}
