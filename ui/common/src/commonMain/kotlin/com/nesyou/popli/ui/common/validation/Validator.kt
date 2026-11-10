package com.nesyou.popli.ui.common.validation


import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.biography_too_long
import com.nesyou.popli.resources.email_cannot_be_empty
import com.nesyou.popli.resources.email_is_too_long
import com.nesyou.popli.resources.enter_a_valid_email_address
import com.nesyou.popli.resources.field_required
import com.nesyou.popli.resources.invalid_phone_number
import com.nesyou.popli.resources.invalid_username
import com.nesyou.popli.resources.name_cannot_be_empty
import com.nesyou.popli.resources.name_is_too_long
import com.nesyou.popli.resources.name_is_too_short
import com.nesyou.popli.resources.password_cannot_be_empty
import com.nesyou.popli.resources.password_confirmation_cannot_be_empty
import com.nesyou.popli.resources.password_digit
import com.nesyou.popli.resources.password_do_not_match
import com.nesyou.popli.resources.password_length_must_be
import com.nesyou.popli.resources.password_letter


enum class PasswordStrength {
    Length,
    Letter,
    Digit
}

object Validator {


    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private const val PASSWORD_MIN_LENGTH = 8
    private const val PASSWORD_MAX_LENGTH = 128


    fun validateEmail(email: String): ValidationResult =
        when {
            email.isEmpty() -> ValidationResult.Invalid(Res.string.email_cannot_be_empty)
            email.length > 254 -> ValidationResult.Invalid(Res.string.email_is_too_long)
            !EMAIL_REGEX.matches(email) -> ValidationResult.Invalid(Res.string.enter_a_valid_email_address)
            else -> ValidationResult.Valid
        }

    fun validateEmailForLogin(email: String): ValidationResult =
        when {
            email.isEmpty() -> ValidationResult.Invalid(Res.string.email_cannot_be_empty)
            email.length > 254 -> ValidationResult.Invalid(Res.string.email_is_too_long)
            else -> ValidationResult.Valid
        }

    fun fullNameValidator(name: String): ValidationResult =
        when {
            name.isEmpty() -> ValidationResult.Invalid(Res.string.name_cannot_be_empty)
            name.length < 4 -> ValidationResult.Invalid(Res.string.name_is_too_short)
            name.length > 100 -> ValidationResult.Invalid(Res.string.name_is_too_long)
            else -> ValidationResult.Valid
        }

    fun validateUsername(username: String): ValidationResult = when {
        username.isBlank() -> ValidationResult.Invalid(Res.string.field_required)
        !Regex("[a-z0-9_]{3,30}").matches(username) ->
            ValidationResult.Invalid(Res.string.invalid_username)
        else -> ValidationResult.Valid
    }

    fun validatePhoneNumber(phoneNumber: String): ValidationResult = when {
        phoneNumber.isEmpty() -> ValidationResult.Valid
        phoneNumber.length > 30 || !Regex("\\+?[0-9][0-9 ()-]*[0-9]").matches(phoneNumber) ->
            ValidationResult.Invalid(Res.string.invalid_phone_number)
        else -> ValidationResult.Valid
    }

    fun validateBio(bio: String): ValidationResult =
        if (characterCount(bio) > 500) ValidationResult.Invalid(Res.string.biography_too_long)
        else ValidationResult.Valid

    fun validatePasswordForLogin(password: String): ValidationResult = when {
        password.isEmpty() ->
            ValidationResult.Invalid(Res.string.password_cannot_be_empty)

        password.length > PASSWORD_MAX_LENGTH ->
            ValidationResult.Invalid(Res.string.password_length_must_be)

        else -> ValidationResult.Valid
    }

    fun validatePassword(password: String): ValidationResult = when {
        password.isEmpty() ->
            ValidationResult.Invalid(Res.string.password_cannot_be_empty)

        password.length !in PASSWORD_MIN_LENGTH..PASSWORD_MAX_LENGTH ->
            ValidationResult.Invalid(Res.string.password_length_must_be)


        password.none { it.isDigit() } ->
            ValidationResult.Invalid(Res.string.password_digit)

        password.none { it.isLetter() } ->
            ValidationResult.Invalid(Res.string.password_letter)

        else -> ValidationResult.Valid
    }


    fun passwordStrength(password: String): ImmutableList<PasswordStrength> = ImmutableList(buildList {
        if (password.length in PASSWORD_MIN_LENGTH..PASSWORD_MAX_LENGTH)
            add(PasswordStrength.Length)

        if (password.any { it.isLetter() })
            add(PasswordStrength.Letter)

        if (password.any { it.isDigit() })
            add(PasswordStrength.Digit)

    })

    fun validatePasswordConfirmation(
        password: String,
        confirmation: String
    ): ValidationResult =
        if (confirmation.isEmpty())
            ValidationResult.Invalid(Res.string.password_confirmation_cannot_be_empty)
        else if (password != confirmation) {
            ValidationResult.Invalid(Res.string.password_do_not_match)
        } else {
            ValidationResult.Valid
        }


    fun allValid(vararg results: ValidationResult?): Boolean =
        results.all { it?.isValid == true }

    private fun characterCount(value: String): Int = value.indices.count { index ->
        index == 0 || !value[index].isLowSurrogate() || !value[index - 1].isHighSurrogate()
    }

}
