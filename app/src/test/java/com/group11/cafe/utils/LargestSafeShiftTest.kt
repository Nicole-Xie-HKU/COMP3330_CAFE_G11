package com.group11.cafe.utils

import com.group11.cafe.data.model.Session
import org.junit.Assert.assertEquals
import org.junit.Test

class LargestSafeShiftTest {
    private val talk = Session(id = "a", title = "Talk", startTime = "09:00", endTime = "10:00")
    private val lunch = Session(id = "b", title = "Lunch", startTime = "10:30", endTime = "11:00", fixedTime = true)

    @Test
    fun stopsBeforeTheFixedSession() {
        assertEquals(30, ShiftAmount.largestSafe(listOf(talk, lunch), talk, 60))
    }

    @Test
    fun keepsAmountWhenNothingClashes() {
        assertEquals(15, ShiftAmount.largestSafe(listOf(talk, lunch), talk, 15))
    }

    @Test
    fun movingFixedToo() {
        val all = listOf(talk, lunch.copy(fixedTime = false))
        assertEquals(60, ShiftAmount.largestSafe(all, talk, 60))
    }
}
