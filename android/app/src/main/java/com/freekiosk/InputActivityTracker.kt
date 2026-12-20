package com.freekiosk

import android.os.SystemClock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Remembers when somebody last touched the screen or pressed a key in FreeKiosk's own
 * window, for the "Last Input" status value (MQTT timestamp sensor and REST status).
 *
 * Only real input counts: MainActivity reports the first press of each touch gesture and
 * each key press. A page scrolling or navigating by itself does not change it.
 *
 * The value is a wall-clock time, so Home Assistant can show it as "x minutes ago" and an
 * automation can use it in a time trigger with an offset. Until the first input it is the
 * time FreeKiosk started.
 */
object InputActivityTracker {

    /**
     * After this many seconds without input, the next input publishes the status at once,
     * so Home Assistant sees right away that somebody is using the tablet.
     */
    const val PUBLISH_AFTER_IDLE_SECONDS = 5L

    /**
     * The status is published again this long after the last input of a burst, so the
     * published value is the real last input, not the first one of the burst.
     */
    const val TRAILING_PUBLISH_DELAY_MS = 3000L

    @Volatile
    private var lastInputElapsed: Long = SystemClock.elapsedRealtime()

    @Volatile
    private var lastInputWallMs: Long = System.currentTimeMillis()

    /**
     * Records an input at [elapsed] (elapsedRealtime ms) and [wallMs] (currentTimeMillis).
     *
     * @return true when the previous input was at least [PUBLISH_AFTER_IDLE_SECONDS] ago,
     *         i.e. the caller should publish the status now.
     */
    @Synchronized
    fun noteInput(
        elapsed: Long = SystemClock.elapsedRealtime(),
        wallMs: Long = System.currentTimeMillis(),
    ): Boolean {
        val wasIdle = elapsed - lastInputElapsed >= PUBLISH_AFTER_IDLE_SECONDS * 1000
        lastInputElapsed = elapsed
        lastInputWallMs = wallMs
        return wasIdle
    }

    /** Milliseconds since the last input, on the monotonic clock, never negative. */
    fun millisSinceLastInput(elapsed: Long = SystemClock.elapsedRealtime()): Long =
        (elapsed - lastInputElapsed).coerceAtLeast(0)

    /** The last input as ISO 8601 in UTC, e.g. 2026-12-20T16:13:40Z (a Home Assistant timestamp). */
    fun lastInputIso(): String = formatIso(lastInputWallMs)

    internal fun formatIso(wallMs: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(wallMs))

    /** Test hook: set the last input. */
    internal fun resetForTest(elapsed: Long, wallMs: Long = 0) {
        lastInputElapsed = elapsed
        lastInputWallMs = wallMs
    }
}
