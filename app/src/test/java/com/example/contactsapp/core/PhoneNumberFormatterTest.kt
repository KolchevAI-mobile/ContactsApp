package com.example.contactsapp.core

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneNumberFormatterTest {

    @Test
    fun WHEN_phone_contains_spaces_and_dashes_THEN_only_digits_and_plus_remain() {
        val result = normalizePhoneNumber("+7 (999) 111-22-33")

        assertEquals("+79991112233", result)
    }
}
