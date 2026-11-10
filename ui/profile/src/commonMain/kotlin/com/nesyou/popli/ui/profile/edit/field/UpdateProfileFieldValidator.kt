package com.nesyou.popli.ui.profile.edit.field

import androidx.compose.runtime.Immutable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.new_password_must_differ
import com.nesyou.popli.resources.old_password_incorrect
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.common.validation.Validator
import com.nesyou.popli.ui.navigation.ProfileField

@Immutable
data class UpdateProfileFieldValidation(
    val value: ValidationResult? = null,
    val oldPassword: ValidationResult? = null,
    val confirmation: ValidationResult? = null,
) {
    val isValid: Boolean
        get() = value?.isValid == true && oldPassword?.isValid != false && confirmation?.isValid != false
}

internal object UpdateProfileFieldValidator {

    fun validate(
        field: ProfileField,
        value: String,
        oldPassword: String = "",
        confirmation: String = "",
        currentPassword: String = "",
    ): UpdateProfileFieldValidation {
        val result = when (field) {
            ProfileField.Name -> Validator.fullNameValidator(value)
            ProfileField.Username -> Validator.validateUsername(value)
            ProfileField.Phone -> Validator.validatePhoneNumber(value)
            ProfileField.About -> Validator.validateBio(value)
            ProfileField.Password -> if (value.isNotEmpty() && value == currentPassword) {
                ValidationResult.Invalid(Res.string.new_password_must_differ)
            } else Validator.validatePassword(value)
        }
        if (field != ProfileField.Password) return UpdateProfileFieldValidation(value = result)
        val oldPasswordValidation = Validator.validatePasswordForLogin(oldPassword)
        return UpdateProfileFieldValidation(
            value = result,
            oldPassword = when {
                !oldPasswordValidation.isValid -> oldPasswordValidation
                oldPassword != currentPassword -> ValidationResult.Invalid(Res.string.old_password_incorrect)
                else -> ValidationResult.Valid
            },
            confirmation = Validator.validatePasswordConfirmation(
                password = value,
                confirmation = confirmation,
            ),
        )
    }
}
