package com.nesyou.popli.ui.profile.edit.field

import com.nesyou.popli.ui.navigation.ProfileField
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UpdateProfileFieldValidationTest {
    @Test
    fun usesRegistrationNameLengthRules() {
        assertFalse(validate(ProfileField.Name, " "))
        assertFalse(validate(ProfileField.Name, "Abc"))
        assertTrue(validate(ProfileField.Name, "Abcd"))
        assertTrue(validate(ProfileField.Name, "a".repeat(100)))
        assertFalse(validate(ProfileField.Name, "a".repeat(101)))
    }

    @Test
    fun validatesAllPasswordInputsAndConfirmation() {
        assertFalse(password(old = "", new = "newPassword123", confirmation = "newPassword123"))
        assertFalse(password(old = "wrong", new = "newPassword123", confirmation = "newPassword123"))
        assertFalse(password(old = "demo1234", new = "demo1234", confirmation = "demo1234"))
        assertFalse(password(old = "demo1234", new = "short", confirmation = "short"))
        assertFalse(password(old = "demo1234", new = "newPassword123", confirmation = "different"))
        assertFalse(password(old = "demo1234", new = "passwordonly", confirmation = "passwordonly"))
        assertFalse(password(old = "demo1234", new = "123456789", confirmation = "123456789"))
        assertTrue(password(old = "demo1234", new = "newPassword123", confirmation = "newPassword123"))
    }

    private fun validate(field: ProfileField, value: String): Boolean =
        UpdateProfileFieldValidator.validate(field = field, value = value).isValid

    private fun password(old: String, new: String, confirmation: String): Boolean =
        UpdateProfileFieldValidator.validate(
            field = ProfileField.Password,
            value = new,
            oldPassword = old,
            confirmation = confirmation,
            currentPassword = "demo1234",
        ).isValid
}
