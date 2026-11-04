package com.nesyou.popli.ui.home.models

import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.common.validation.allValid

internal data class SellValidation(
    val title: ValidationResult,
    val description: ValidationResult,
    val category: ValidationResult,
    val condition: ValidationResult,
    val photos: ValidationResult,
    val sellingMethod: ValidationResult,
    val price: ValidationResult,
    val increment: ValidationResult,
    val start: ValidationResult,
    val end: ValidationResult,
    val weight: ValidationResult,
    val dimensions: ValidationResult,
    val attributes: Map<String, ValidationResult>,
) {
    fun isStepValid(step: Int): Boolean = when (step) {
        1 -> allValid(title, description, category, condition, photos) && attributes.values.all { it.isValid }
        2 -> sellingMethod.isValid
        3 -> allValid(weight, dimensions)
        4 -> allValid(price, increment, start, end)
        5 -> listOf(1, 2, 3, 4).all(::isStepValid)
        else -> true
    }

    fun firstInvalidStep(): Int? = listOf(1, 2, 3, 4).firstOrNull { !isStepValid(it) }
}
