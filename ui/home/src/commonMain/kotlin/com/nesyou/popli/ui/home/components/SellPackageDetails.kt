package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.centimeters
import com.nesyou.popli.resources.dimensions_hint
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.kilograms
import com.nesyou.popli.resources.morocco
import com.nesyou.popli.resources.package_details
import com.nesyou.popli.resources.package_details_hint
import com.nesyou.popli.resources.package_dimensions
import com.nesyou.popli.resources.package_weight
import com.nesyou.popli.resources.shipping_region
import com.nesyou.popli.resources.weight_hint
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.common.validation.ValidationResult
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellPackageDetails(
    weight: TextFieldState,
    dimensions: TextFieldState,
    region: String,
    weightValidation: ValidationResult? = null,
    dimensionsValidation: ValidationResult? = null,
    onRegionChange: (String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .25f),
        border =
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f),
            ),
    ) {
        Column {
            SellHeading(
                icon = Res.drawable.ic_package,
                title =  Res.string.package_details,
                subtitle = Res.string.package_details_hint,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        PackageField(
                            label = Res.string.package_weight,
                            state = weight,
                            validationResult = weightValidation,

                            hint = Res.string.weight_hint,
                            unit = Res.string.kilograms,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(.9f),
                        )
                        PackageField(
                            label = Res.string.package_dimensions,
                            state = dimensions,
                            validationResult = dimensionsValidation,

                            hint = Res.string.dimensions_hint,
                            unit = Res.string.centimeters,
                            keyboardType = KeyboardType.Text,
                            modifier = Modifier.weight(1.1f),
                        )
                    }
                    SellDropdown(
                        label = Res.string.shipping_region,
                        value = region,
                        options = listOf(stringResource(Res.string.morocco)),
                        onSelect = onRegionChange,
                        icon = Res.drawable.ic_map_pin,
                    )
                }
            }
        }
    }
}

@Composable
private fun PackageField(
    label: StringResource,
    state: TextFieldState,
    hint: StringResource,
    validationResult: ValidationResult?,
    unit: StringResource,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text =
                buildAnnotatedString {
                    append(stringResource(label))
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.error)) { append(" *") }
                },
            style = MaterialTheme.typography.labelLarge,
        )
        OutlinedTextField(
            state = state,
            placeholder = { Text(stringResource(hint)) },
            isError = validationResult?.isValid == false,
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.small,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = {
                Surface(
                    modifier = Modifier.padding(end = 6.dp),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .4f),
                ) {
                    Text(
                        text = stringResource(unit),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            colors =
                OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
        )
        FieldError(validationResult = validationResult)
    }
}
