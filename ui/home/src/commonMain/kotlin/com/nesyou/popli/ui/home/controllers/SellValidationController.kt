package com.nesyou.popli.ui.home.controllers

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.sell.SellState
import com.nesyou.popli.ui.home.utils.SellValidator
import kotlin.time.Clock
import kotlin.time.Instant

@Stable
class SellValidationController {
    private val results = mutableStateMapOf<SellInput, ValidationResult>()
    private val validatedText = mutableMapOf<SellInput, String>()

    fun validateStep(state: SellState, now: Instant = Clock.System.now()): Boolean {
        val validation = SellValidator.validate(state = state, now = now)
        val current = mapOf(
            SellInput.Title to validation.title,
            SellInput.Description to validation.description,
            SellInput.Category to validation.category,
            SellInput.Condition to validation.condition,
            SellInput.Photos to validation.photos,
            SellInput.SellingMethod to validation.sellingMethod,
            SellInput.Price to validation.price,
            SellInput.Increment to validation.increment,
            SellInput.Start to validation.start,
            SellInput.End to validation.end,
            SellInput.Weight to validation.weight,
            SellInput.Dimensions to validation.dimensions,
        ) + validation.attributes.mapKeys { SellInput.Attribute(it.key) }
        results.putAll(current.filterKeys { state.step == 5 || it.step == state.step })
        state.textFields.inputs().forEach { (field, input) ->
            if (state.step == 5 || field.step == state.step) validatedText[field] = input.text.toString()
        }
        return validation.isStepValid(state.step)
    }

    fun onTextChanged(field: SellInput, text: String) {
        if (validatedText[field] != text) {
            results.remove(field)
            validatedText.remove(field)
        }
    }

    fun clear(field: SellInput) {
        results.remove(field)
    }

    fun resetAttributes() {
        results.keys.filterIsInstance<SellInput.Attribute>().forEach { results.remove(it) }
        validatedText.keys.filterIsInstance<SellInput.Attribute>().forEach { validatedText.remove(it) }
    }

    fun result(field: SellInput): ValidationResult? = results[field]

    fun hasErrors(step: Int): Boolean =
        results.any { (field, result) -> (step == 5 || field.step == step) && !result.isValid }

    internal fun firstInvalidStep(): Int? =
        results.filterValues { !it.isValid }.keys.minOfOrNull { it.step }
}
