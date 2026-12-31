package com.mahimmazidul.tiringbiring.core.domain.model

/** How much data a backup file moved, so the UI can say what actually happened. */
data class BackupSummary(
    val tasks: Int = 0,
    val projects: Int = 0,
    val tags: Int = 0,
    val habits: Int = 0,
    val people: Int = 0,
    val moments: Int = 0,
    val reminders: Int = 0,
    val timerSessions: Int = 0,
    val quotes: Int = 0,
    val notes: Int = 0,
) {
    val total: Int get() = tasks + projects + tags + habits + people + moments +
        reminders + timerSessions + quotes + notes
}
