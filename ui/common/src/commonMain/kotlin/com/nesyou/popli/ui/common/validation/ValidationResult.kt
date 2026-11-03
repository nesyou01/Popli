package com.nesyou.popli.ui.common.validation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Immutable
sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val messageId: StringResource) : ValidationResult()

    val isValid: Boolean get() = this is Valid
    val errorMsgId: StringResource? get() = (this as? Invalid)?.messageId

    @Composable
    fun errorMsg(): String? = errorMsgId?.let { stringResource(it) }
}

fun allValid(vararg results: ValidationResult?): Boolean = results.all { it?.isValid == true }
