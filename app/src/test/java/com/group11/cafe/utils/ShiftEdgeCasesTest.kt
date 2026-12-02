package com.group11.cafe.utils

import com.group11.cafe.data.model.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftEdgeCasesTest {

    private val doors = Session(id = "1", title = "Doors open", startTime = "10:00", endTime = "10:30")
    private val demos = Session(id = "2", title = "Robot demos", startTime = "11:00", endTime = "12:00")
    private val lunch = Session(id = "3", title = "Lunch", startTime = "12:00", endTime = "12:45", fixedTime = true)
    private val judging = Session(id = "4", title = "Judging", startTime = "12:45", endTime = "13:45")
    private val day = listOf(doors, demos, lunch, judging)

    @Test
    fun backToBackSessionsDoNotClash() {
        // Demos end at 12:00 and lunch starts at 12:00: touching is not overlapping.
        assertTrue(ShiftUtils.clashes(day, listOf(demos)).isEmpty())
    }

    @Test
    fun runningLateIntoAFixedSessionIsAClash() {
        val moved = ShiftUtils.move(ShiftUtils.sessionsToMove(day, demos), 5)
        assertEquals(listOf("Lunch"), ShiftUtils.clashes(day, moved))
    }

    @Test
    fun runningEarlyIntoAnEarlierSessionIsAClash() {
        // Judging moves 30 min early and would sit on top of the fixed lunch.
        val moved = ShiftUtils.move(ShiftUtils.sessionsToMove(day, judging), -30)
        assertEquals(listOf("Lunch"), ShiftUtils.clashes(day, moved))
    }

    @Test
    fun movingTheWholeDaySkipsFixedSessions() {
        val first = ShiftAmount.earliest(day)!!
        val moved = ShiftUtils.sessionsToMove(day, first)

        assertEquals("Doors open", first.title)
        assertEquals(listOf("1", "2", "4"), moved.map { it.id })
    }

    @Test
    fun movedMinutesAddUpOverSeveralShifts() {
        val once = ShiftUtils.move(listOf(judging), 15)
        val twice = ShiftUtils.move(once, -5)

        assertEquals(10, twice[0].movedMinutes)
        assertEquals("12:55", twice[0].startTime)
        assertEquals("13:55", twice[0].endTime)
    }

    @Test
    fun endingExactlyAtMidnightIsBlocked() {
        val late = Session(id = "9", startTime = "23:00", endTime = "23:45")

        assertFalse(ShiftUtils.passesMidnight(listOf(late), 10))
        assertTrue(ShiftUtils.passesMidnight(listOf(late), 15))
    }

    @Test
    fun startingBeforeMidnightIsBlocked() {
        val early = Session(id = "9", startTime = "0:30", endTime = "1:00")

        assertFalse(ShiftUtils.passesMidnight(listOf(early), -30))
        assertTrue(ShiftUtils.passesMidnight(listOf(early), -35))
    }

    @Test
    fun largestSafeWorksWhenRunningEarly() {
        // Judging can only come 0 minutes earlier, lunch is directly before it.
        assertEquals(0, ShiftAmount.largestSafe(day, judging, -30))
        // Demos can come up to 30 minutes earlier before hitting doors open...
        assertEquals(-30, ShiftAmount.largestSafe(listOf(doors, demos), demos, -60))
        // ...but not in the full day, where judging would be pulled into the fixed lunch.
        assertEquals(0, ShiftAmount.largestSafe(day, demos, -60))
    }

    @Test
    fun largestSafeRoundsToFiveMinuteSteps() {
        assertEquals(15, ShiftAmount.largestSafe(listOf(doors), doors, 17))
        assertEquals(-15, ShiftAmount.largestSafe(listOf(doors), doors, -17))
    }

    @Test
    fun clampKeepsTheShiftInRange() {
        assertEquals(240, ShiftAmount.clamp(500))
        assertEquals(-120, ShiftAmount.clamp(-500))
        assertEquals(35, ShiftAmount.clamp(35))
        assertEquals("+30 min", ShiftAmount.label(30))
        assertEquals("-15 min", ShiftAmount.label(-15))
        assertEquals("0 min", ShiftAmount.label(0))
    }

    @Test
    fun sessionOverlapCheckIgnoresTheSessionBeingEdited() {
        assertNull(SessionValidator.overlap(day, "11:00", "12:00", ignoreSessionId = "2"))
        assertEquals("Overlaps with Robot demos.", SessionValidator.overlap(day, "11:30", "11:45", null))
        assertNull(SessionValidator.overlap(day, "10:30", "11:00", null))
    }

    @Test
    fun eventCodesMustBeUppercase() {
        // The join screen uppercases and trims before checking.
        assertFalse(EventCodes.valid("ajkz29"))
        assertTrue(EventCodes.valid(" ajkz29 ".trim().uppercase()))
    }
}
