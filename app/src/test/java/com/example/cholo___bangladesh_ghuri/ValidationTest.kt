package com.example.cholo___bangladesh_ghuri

import com.example.cholo___bangladesh_ghuri.data.PHONE_REGEX
import com.example.cholo___bangladesh_ghuri.data.cleanPassword
import com.example.cholo___bangladesh_ghuri.data.normalizePhone
import com.example.cholo___bangladesh_ghuri.data.passwordError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {
    @Test fun phonePlus880IsNormalized() {
        assertEquals("01712345678", normalizePhone("+8801712345678"))
    }

    @Test fun phone880IsNormalized() {
        assertEquals("01712345678", normalizePhone("8801712345678"))
    }

    @Test fun banglaDigitsAreConverted() {
        assertEquals("01712345678", normalizePhone("০১৭১২৩৪৫৬৭৮"))
    }

    @Test fun validPhoneMatches() {
        assertTrue(PHONE_REGEX.matches("01712345678"))
    }

    @Test fun shortPhoneFails() {
        assertFalse(PHONE_REGEX.matches("0171234"))
    }

    @Test fun wrongOperatorDigitFails() {
        assertFalse(PHONE_REGEX.matches("01212345678"))
    }

    @Test fun cleanPasswordRemovesSpaces() {
        assertEquals("Abc123", cleanPassword("Abc 123"))
    }

    @Test fun cleanPasswordCutsAt16() {
        assertEquals(16, cleanPassword("A1@aaaaaaaaaaaaaaaaaaaaaa").length)
    }

    @Test fun strongPasswordIsAccepted() {
        assertNull(passwordError("Cholo@2026", false))
    }

    @Test fun shortPasswordIsRejected() {
        assertNotNull(passwordError("Ab1@", false))
    }

    @Test fun passwordWithoutNumberIsRejected() {
        assertNotNull(passwordError("Cholo@Trip", false))
    }

    @Test fun passwordWithoutCapitalIsRejected() {
        assertNotNull(passwordError("cholo@2026", false))
    }

    @Test fun passwordWithoutSpecialIsRejected() {
        assertNotNull(passwordError("Cholo2026a", false))
    }
}