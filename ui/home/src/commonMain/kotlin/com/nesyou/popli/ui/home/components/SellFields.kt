package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_chevron_down
import com.nesyou.popli.resources.kilograms
import com.nesyou.popli.resources.mad
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.core.components.AppDropdownMenu
import com.nesyou.popli.ui.core.components.AppDropdownMenuItem
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellField(
    label: StringResource,
    state: TextFieldState,
    hint: StringResource,
    validationResult: ValidationResult? = null,
    limit: Int? = null,
    multiline: Boolean = false,
    money: Boolean = false,
    unit: StringResource? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(label) + " *",
            style = MaterialTheme.typography.labelLarge
        )

        OutlinedTextField(
            state = state,
            placeholder = { Text(stringResource(hint)) },
            isError = validationResult?.isValid == false,
            inputTransformation = limit?.let { InputTransformation.maxLength(it) },
            modifier =
                Modifier.fillMaxWidth()
                    .then(if (multiline) Modifier.height(112.dp) else Modifier),
            lineLimits = if (multiline) TextFieldLineLimits.MultiLine() else TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.small,
            keyboardOptions =
                KeyboardOptions(
                    keyboardType =
                        if (money || unit == Res.string.kilograms) KeyboardType.Decimal
                        else KeyboardType.Text
                ),
            trailingIcon =
                if (limit != null || money || unit != null) {
                    {
                        Text(
                            text =
                                if (unit != null) stringResource(unit)
                                else if (money) stringResource(Res.string.mad)
                                else "${state.text.length}/$limit",
                            modifier = Modifier.padding(horizontal = 12.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else null,
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
        )

        FieldError(validationResult = validationResult)
    }
}

@Composable
internal fun SellDropdown(
    label: StringResource,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = stringResource(label) + " *", style = MaterialTheme.typography.labelLarge)

        Box {
            OutlinedCard(onClick = { expanded = true }, shape = MaterialTheme.shapes.small) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icon != null)
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 10.dp).size(22.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                    Text(
                        text = value,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )

                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AppDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    AppDropdownMenuItem(
                        text = option,
                        onClick = {
                            onSelect(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun <T> SellDropdownOptions(
    label: String,
    value: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedCard(onClick = { expanded = true }, shape = MaterialTheme.shapes.small) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = value,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_chevron_down),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (id, text) ->
                    AppDropdownMenuItem(text = text, onClick = { onSelect(id); expanded = false })
                }
            }
        }
    }
}
