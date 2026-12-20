package com.freekiosk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputActivityTrackerTest {

    @Test
    fun formatsUtcIso8601() {
        assertEquals("1970-01-01T00:00:00Z", InputActivityTracker.formatIso(0))
        assertEquals("2026-12-20T16:13:40Z", InputActivityTracker.formatIso(1_797_783_220_000))
    }

    @Test
    fun inputSetsTheTimestamp() {
        InputActivityTracker.resetForTest(elapsed = 0, wallMs = 0)
        InputActivityTracker.noteInput(elapsed = 60_000, wallMs = 1_797_783_220_000)
        assertEquals("2026-12-20T16:13:40Z", InputActivityTracker.lastInputIso())
        assertEquals(500, InputActivityTracker.millisSinceLastInput(60_500))
    }

    @Test
    fun asksForImmediatePublishOnlyAfterIdle() {
        InputActivityTracker.resetForTest(elapsed = 0)
        assertTrue(InputActivityTracker.noteInput(elapsed = 5_000, wallMs = 5_000))
        assertFalse(InputActivityTracker.noteInput(elapsed = 6_000, wallMs = 6_000))
        assertFalse(InputActivityTracker.noteInput(elapsed = 10_999, wallMs = 10_999))
        assertTrue(InputActivityTracker.noteInput(elapsed = 16_000, wallMs = 16_000))
    }

    @Test
    fun millisNeverNegative() {
        InputActivityTracker.resetForTest(elapsed = 50_000)
        assertEquals(0, InputActivityTracker.millisSinceLastInput(40_000))
    }
}
