package com.freekiosk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputActivityTrackerTest {

    @Test
    fun countsWholeSecondsSinceLastInput() {
        InputActivityTracker.resetForTest(10_000)
        assertEquals(0, InputActivityTracker.secondsSinceLastInput(10_999))
        assertEquals(1, InputActivityTracker.secondsSinceLastInput(11_000))
        assertEquals(290, InputActivityTracker.secondsSinceLastInput(300_000))
    }

    @Test
    fun inputResetsTheCounter() {
        InputActivityTracker.resetForTest(0)
        InputActivityTracker.noteInput(60_000)
        assertEquals(0, InputActivityTracker.secondsSinceLastInput(60_500))
        assertEquals(4, InputActivityTracker.secondsSinceLastInput(64_000))
    }

    @Test
    fun asksForPublishOnlyAfterIdle() {
        InputActivityTracker.resetForTest(0)
        assertTrue(InputActivityTracker.noteInput(5_000))
        assertFalse(InputActivityTracker.noteInput(6_000))
        assertFalse(InputActivityTracker.noteInput(10_999))
        assertTrue(InputActivityTracker.noteInput(16_000))
    }

    @Test
    fun neverNegative() {
        InputActivityTracker.resetForTest(50_000)
        assertEquals(0, InputActivityTracker.secondsSinceLastInput(40_000))
    }
}
