package com.nesyou.popli.ui.home.sell

import com.nesyou.popli.domain.home.models.CategoryAttribute
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.description_too_long
import com.nesyou.popli.resources.field_required
import com.nesyou.popli.resources.invalid_option
import com.nesyou.popli.resources.title_too_long
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.common.validation.allValid
import com.nesyou.popli.ui.home.utils.SellValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SellValidatorTest {
    @Test
    fun requiredTextDistinguishesMissingTooLongAndValidValues() {
        assertEquals(ValidationResult.Invalid(Res.string.field_required), SellValidator.validateTitle("  "))
        assertEquals(ValidationResult.Valid, SellValidator.validateTitle("a".repeat(80)))
        assertEquals(ValidationResult.Invalid(Res.string.title_too_long), SellValidator.validateTitle("a".repeat(81)))
        assertEquals(ValidationResult.Valid, SellValidator.validateDescription("a".repeat(500)))
        assertEquals(ValidationResult.Invalid(Res.string.description_too_long), SellValidator.validateDescription("a".repeat(501)))
    }

    @Test
    fun amountsHaveExactBoundsAndRejectExcessPrecision() {
        listOf("0.01", "0,01", "9999999999.99").forEach {
            assertEquals(ValidationResult.Valid, SellValidator.validateAmount(it), it)
        }
        listOf("0", "-1", "1.001", "10000000000", "NaN", "1e2").forEach {
            assertFalse(SellValidator.validateAmount(it).isValid, it)
        }
    }

    @Test
    fun packageMeasurementsValidateEachDimensionAndPrecision() {
        assertTrue(SellValidator.validateWeight("99999.999").isValid)
        assertFalse(SellValidator.validateWeight("100000").isValid)
        assertFalse(SellValidator.validateWeight("1.0001").isValid)
        assertTrue(SellValidator.validateDimensions("32 × 22 × 12").isValid)
        listOf("1 x 2", "1 x 2 x 0", "1 x 2 x NaN", "1 x 2 x 1.001").forEach {
            assertFalse(SellValidator.validateDimensions(it).isValid, it)
        }
    }

    @Test
    fun optionalAttributesAcceptBlankButStillValidateProvidedValues() {
        val definition = CategoryAttribute("size", "Size", "select", listOf("40", "41"), false)
        assertEquals(ValidationResult.Valid, SellValidator.validateAttribute(definition = definition, value = ""))
        assertEquals(ValidationResult.Valid, SellValidator.validateAttribute(definition = definition, value = "40"))
        assertEquals(
            ValidationResult.Invalid(Res.string.invalid_option),
            SellValidator.validateAttribute(definition = definition, value = "99"),
        )
        assertEquals(
            ValidationResult.Invalid(Res.string.field_required),
            SellValidator.validateAttribute(definition = definition.copy(isRequired = true), value = ""),
        )
    }

    @Test
    fun validationRequiresAllResultsToBeExplicitlyValid() {
        assertTrue(allValid(ValidationResult.Valid, ValidationResult.Valid))
        assertFalse(allValid(ValidationResult.Valid, null))
        assertFalse(allValid(ValidationResult.Valid, ValidationResult.Invalid(Res.string.field_required)))
    }
}
