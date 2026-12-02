package com.group11.cafe.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeClockTest {
    @Test
    fun padsSingleDigitHours() {
        assertEquals("09:15", TimeUtils.clock("9:15"))
        assertEquals("14:00", TimeUtils.clock("14:00"))
        assertEquals("00:05", TimeUtils.clock("0:05"))
    }

    @Test
    fun leavesBadInputAlone() {
        assertEquals("soon", TimeUtils.clock("soon"))
    }
}
