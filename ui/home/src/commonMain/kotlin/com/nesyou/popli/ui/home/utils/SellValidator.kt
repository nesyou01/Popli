package com.nesyou.popli.ui.home.utils

import com.nesyou.popli.domain.home.models.CategoryAttribute
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.attribute_too_long
import com.nesyou.popli.resources.category_required
import com.nesyou.popli.resources.condition_required
import com.nesyou.popli.resources.description_too_long
import com.nesyou.popli.resources.end_must_follow_start
import com.nesyou.popli.resources.field_required
import com.nesyou.popli.resources.invalid_decimal
import com.nesyou.popli.resources.invalid_dimensions
import com.nesyou.popli.resources.invalid_integer
import com.nesyou.popli.resources.invalid_option
import com.nesyou.popli.resources.invalid_price
import com.nesyou.popli.resources.invalid_weight
import com.nesyou.popli.resources.photos_required
import com.nesyou.popli.resources.selling_method_required
import com.nesyou.popli.resources.start_must_be_future
import com.nesyou.popli.resources.title_too_long
import com.nesyou.popli.ui.common.media.isValidImageUpload
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.models.SellValidation
import com.nesyou.popli.ui.home.sell.SellState
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.Instant

internal object SellValidator {
    fun validateTitle(value: String): ValidationResult = requiredText(
        value = value, maximum = 80, tooLong = Res.string.title_too_long,
    )

    fun validateDescription(value: String): ValidationResult = requiredText(
        value = value, maximum = 500, tooLong = Res.string.description_too_long,
    )

    fun validateAmount(value: String): ValidationResult = when {
        value.isBlank() -> ValidationResult.Invalid(Res.string.field_required)
        parsePriceMinor(value) == null -> ValidationResult.Invalid(Res.string.invalid_price)
        else -> ValidationResult.Valid
    }

    fun validateWeight(value: String): ValidationResult = when {
        value.isBlank() -> ValidationResult.Invalid(Res.string.field_required)
        measurement(value = value, precision = 3, maximum = 99999.999) == null ->
            ValidationResult.Invalid(Res.string.invalid_weight)

        else -> ValidationResult.Valid
    }

    fun validateDimensions(value: String): ValidationResult = when {
        value.isBlank() -> ValidationResult.Invalid(Res.string.field_required)
        dimensions(value) == null -> ValidationResult.Invalid(Res.string.invalid_dimensions)
        else -> ValidationResult.Valid
    }

    fun validateAttribute(definition: CategoryAttribute, value: String): ValidationResult {
        if (value.isBlank()) return if (definition.isRequired) {
            ValidationResult.Invalid(Res.string.field_required)
        } else ValidationResult.Valid
        return when (definition.type) {
            "select" -> result(value in definition.options, Res.string.invalid_option)
            "integer" -> result(value.toLongOrNull()?.let { it in 0..2147483647L } == true,
                Res.string.invalid_integer)

            "decimal" -> result(
                valid = Regex("[0-9]+(\\.[0-9]+)?").matches(value) &&
                        value.toDoubleOrNull()
                            ?.let { it.isFinite() && it in 0.0..999999999.0 } == true,
                message = Res.string.invalid_decimal,
            )

            else -> result(value.length <= 255, Res.string.attribute_too_long)
        }
    }

    fun validate(
        field: SellInput,
        state: SellState,
        now: Instant = Clock.System.now()
    ): ValidationResult {
        val fields = state.textFields
        return when (field) {
            SellInput.Title -> validateTitle(fields.title.text.toString())
            SellInput.Description -> validateDescription(fields.description.text.toString())
            SellInput.Category -> result(
                state.selectedCategory != null,
                Res.string.category_required
            )

            SellInput.Condition -> result(state.condition != null, Res.string.condition_required)

            SellInput.Photos -> result(
                valid = state.photos.size in 1..10 && state.photos.all { it.isValidImageUpload() },
                message = Res.string.photos_required,
            )

            SellInput.SellingMethod -> result(state.sellingMethod != null, Res.string.selling_method_required)
            SellInput.Price -> validateAmount(fields.price.text.toString())
            SellInput.Increment -> if (state.sellingMethod == SellingMethod.Auction) validateAmount(fields.increment.text.toString()) else ValidationResult.Valid
            SellInput.Start -> if (state.sellingMethod == SellingMethod.Auction) result(
                valid = state.start > now.toEpochMilliseconds(),
                message = Res.string.start_must_be_future,
            ) else ValidationResult.Valid

            SellInput.End -> if (state.sellingMethod == SellingMethod.Auction) result(
                valid = state.end > state.start,
                message = Res.string.end_must_follow_start,
            ) else ValidationResult.Valid

            SellInput.Weight -> if (state.shipping) validateWeight(fields.weight.text.toString()) else ValidationResult.Valid
            SellInput.Dimensions -> if (state.shipping) validateDimensions(fields.dimensions.text.toString()) else ValidationResult.Valid
            is SellInput.Attribute -> {
                val definition =
                    state.selectedCategory?.attributes?.firstOrNull { it.key == field.key }
                if (definition == null) ValidationResult.Valid else validateAttribute(
                    definition = definition,
                    value = fields.attributes[field.key]?.text?.toString().orEmpty(),
                )
            }
        }
    }

    fun validate(state: SellState, now: Instant = Clock.System.now()): SellValidation =
        SellValidation(
            sellingMethod = validate(field = SellInput.SellingMethod, state = state, now = now),
            title = validate(field = SellInput.Title, state = state, now = now),
            description = validate(field = SellInput.Description, state = state, now = now),
            condition = validate(field = SellInput.Condition, state = state, now = now),
            category = validate(field = SellInput.Category, state = state, now = now),
            photos = validate(field = SellInput.Photos, state = state, now = now),
            price = validate(field = SellInput.Price, state = state, now = now),
            increment = validate(field = SellInput.Increment, state = state, now = now),
            start = validate(field = SellInput.Start, state = state, now = now),
            end = validate(field = SellInput.End, state = state, now = now),
            weight = validate(field = SellInput.Weight, state = state, now = now),
            dimensions = validate(field = SellInput.Dimensions, state = state, now = now),
            attributes = state.selectedCategory?.attributes.orEmpty().associate { definition ->
                definition.key to validateAttribute(
                    definition = definition,
                    value = state.textFields.attributes[definition.key]?.text?.toString().orEmpty(),
                )
            },
        )

    private fun requiredText(
        value: String,
        maximum: Int,
        tooLong: StringResource
    ): ValidationResult = when {
        value.isBlank() -> ValidationResult.Invalid(Res.string.field_required)
        value.length > maximum -> ValidationResult.Invalid(tooLong)
        else -> ValidationResult.Valid
    }

    private fun result(valid: Boolean, message: StringResource): ValidationResult =
        if (valid) ValidationResult.Valid else ValidationResult.Invalid(message)

    internal fun parsePriceMinor(value: String): Long? {
        val normalized = value.trim().replace(',', '.')
        if (!Regex("[0-9]+(\\.[0-9]{1,2})?").matches(normalized)) return null
        val parts = normalized.split('.')
        val whole = parts[0].toLongOrNull() ?: return null
        if (whole > 9999999999L) return null
        val fraction = parts.getOrNull(1)?.padEnd(2, '0')?.toLong() ?: 0
        return (whole * 100 + fraction).takeIf { it in 1..999999999999L }
    }

    internal fun measurement(value: String, precision: Int, maximum: Double): Double? {
        val normalized = value.trim().replace(',', '.')
        if (!Regex("[0-9]+(\\.[0-9]{1,$precision})?").matches(normalized)) return null
        return normalized.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 && it <= maximum }
    }

    internal fun dimensions(value: String): List<Double>? {
        val sides = value.split(Regex("[×xX*]"))
        if (sides.size != 3) return null
        return sides.map { measurement(it, 2, 999999.99) ?: return null }
    }
}
