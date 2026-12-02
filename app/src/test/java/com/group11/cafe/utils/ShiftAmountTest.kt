package com.group11.cafe.utils

import com.group11.cafe.data.model.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShiftAmountTest {

    @Test
    fun clampKeepsValuesInRange() {
        assertEquals(-120, ShiftAmount.clamp(-500))
        assertEquals(240, ShiftAmount.clamp(300))
        assertEquals(35, ShiftAmount.clamp(35))
    }

    @Test
    fun labelShowsSign() {
        assertEquals("+20 min", ShiftAmount.label(20))
        assertEquals("-5 min", ShiftAmount.label(-5))
        assertEquals("0 min", ShiftAmount.label(0))
    }

    @Test
    fun earliestPicksSmallestStartTime() {
        val sessions = listOf(
            Session(id = "a", startTime = "14:00"),
            Session(id = "b", startTime = "9:30"),
            Session(id = "c", startTime = "11:00")
        )
        assertEquals("b", ShiftAmount.earliest(sessions)?.id)
    }

    @Test
    fun earliestOfEmptyListIsNull() {
        assertNull(ShiftAmount.earliest(emptyList()))
    }
}
