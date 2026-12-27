package com.mahimmazidul.tiringbiring.core.ui.format

import org.junit.Assert.assertEquals
import org.junit.Test

/** Tracked time is read at a glance on a task row, so the four shapes are pinned down. */
class TrackedTimeTest {

    @Test
    fun nothingTrackedPrintsNothing() {
        assertEquals("", formatTrackedTime(0L))
        assertEquals("", formatTrackedTime(-5_000L))
    }

    @Test
    fun underAMinuteStaysInSeconds() {
        assertEquals("1s", formatTrackedTime(1_000L))
        assertEquals("59s", formatTrackedTime(59_000L))
    }

    @Test
    fun minutesReadAsMinutes() {
        assertEquals("1m", formatTrackedTime(60_000L))
        assertEquals("25m", formatTrackedTime(25 * 60_000L))
        assertEquals("59m", formatTrackedTime(59 * 60_000L + 59_000L))
    }

    @Test
    fun hoursCarryTheirMinutes() {
        assertEquals("1h", formatTrackedTime(60 * 60_000L))
        assertEquals("1h 20m", formatTrackedTime(80 * 60_000L))
        assertEquals("12h 5m", formatTrackedTime((12 * 60 + 5) * 60_000L))
    }

    @Test
    fun aLongSessionDoesNotWrapOrGoNegative() {
        assertEquals("48h", formatTrackedTime(48 * 60 * 60_000L))
    }
}
