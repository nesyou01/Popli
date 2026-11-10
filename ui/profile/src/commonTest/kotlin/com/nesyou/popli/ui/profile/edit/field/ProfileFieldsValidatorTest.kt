package com.nesyou.popli.ui.profile.edit.field

import com.nesyou.popli.ui.common.validation.Validator

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileFieldsValidatorTest {
    @Test
    fun validatesUsernameFormatAndLength() {
        for (value in listOf("", "ab", "Uppercase", "has space", "has-dash", "a".repeat(31))) {
            assertFalse(Validator.validateUsername(value).isValid, value)
        }
        assertTrue(Validator.validateUsername("abc").isValid)
        assertTrue(Validator.validateUsername("buyer_123").isValid)
        assertTrue(Validator.validateUsername("a".repeat(30)).isValid)
    }

    @Test
    fun validatesOptionalPhoneAndBiography() {
        assertTrue(Validator.validatePhoneNumber("").isValid)
        assertTrue(Validator.validatePhoneNumber("+212 6 12 34 56 78").isValid)
        assertTrue(Validator.validatePhoneNumber("1".repeat(30)).isValid)
        for (phone in listOf("call me", "+", "123+456", "1".repeat(31))) {
            assertFalse(Validator.validatePhoneNumber(phone).isValid, phone)
        }
        assertTrue(Validator.validateBio("").isValid)
        assertTrue(Validator.validateBio("😀".repeat(500)).isValid)
        assertFalse(Validator.validateBio("a".repeat(501)).isValid)
    }

}
