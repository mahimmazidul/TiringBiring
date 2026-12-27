package com.mahimmazidul.tiringbiring.core.ui.format

/**
 * "1h 20m", "12m", "40s" — the shortest honest way to say how long a task has been focused on.
 * Under a minute stays in seconds so a just-started task does not read as zero.
 */
fun formatTrackedTime(millis: Long): String {
    if (millis <= 0L) return ""
    val seconds = millis / MILLIS_PER_SECOND
    if (seconds < SECONDS_PER_MINUTE) return "${seconds}s"
    val minutes = seconds / SECONDS_PER_MINUTE
    if (minutes < MINUTES_PER_HOUR) return "${minutes}m"
    val hours = minutes / MINUTES_PER_HOUR
    val rest = minutes % MINUTES_PER_HOUR
    return if (rest == 0L) "${hours}h" else "${hours}h ${rest}m"
}

private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
private const val MINUTES_PER_HOUR = 60L
