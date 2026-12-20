package com.freekiosk

import android.os.SystemClock

/**
 * Remembers when somebody last touched the screen or pressed a key in FreeKiosk's own
 * window, for the "Seconds Since Last Input" status value (MQTT sensor and REST status).
 *
 * Only real input counts: MainActivity reports the first press of each touch gesture and
 * each key press. A page scrolling or navigating by itself does not reset it.
 *
 * Uses the monotonic elapsedRealtime clock, so a change of the wall clock (NTP, time zone)
 * cannot make the value jump. Counts from app start until the first input.
 */
object InputActivityTracker {

    /**
     * After this many seconds without input, the next input publishes the status at once,
     * so Home Assistant sees the value drop to 0 without waiting for the periodic publish.
     * Below it, inputs only update the timestamp (no publish storm while someone types).
     */
    const val PUBLISH_AFTER_IDLE_SECONDS = 5L

    @Volatile
    private var lastInputAt: Long = SystemClock.elapsedRealtime()

    /**
     * Records an input at [now] (elapsedRealtime milliseconds).
     *
     * @return true when the previous input was at least [PUBLISH_AFTER_IDLE_SECONDS] ago,
     *         i.e. the caller should publish the status now.
     */
    @Synchronized
    fun noteInput(now: Long = SystemClock.elapsedRealtime()): Boolean {
        val wasIdle = now - lastInputAt >= PUBLISH_AFTER_IDLE_SECONDS * 1000
        lastInputAt = now
        return wasIdle
    }

    /** Whole seconds since the last input at [now], never negative. */
    fun secondsSinceLastInput(now: Long = SystemClock.elapsedRealtime()): Long =
        ((now - lastInputAt) / 1000).coerceAtLeast(0)

    /** Test hook: set the timestamp of the last input. */
    internal fun resetForTest(lastInput: Long) {
        lastInputAt = lastInput
    }
}
