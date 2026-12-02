package com.group11.cafe.utils

import org.junit.Assert.*
import org.junit.Test

class EventCodesTest {
    @Test fun generatesSixAllowedCharacters() {
        repeat(100) {
            assertTrue(EventCodes.generate().matches(Regex("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{6}")))
        }
    }

    @Test fun rejectsAmbiguousAndMalformedCodes() {
        assertTrue(EventCodes.valid("AJKZ29"))
        for (code in listOf("ABCDE", "ABCDEFG", "ABCDE0", "ABCDE1", "ABCDEI", "ABCDEO", "AB/CD2")) {
            assertFalse(EventCodes.valid(code))
        }
    }
}
