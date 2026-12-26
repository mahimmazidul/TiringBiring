package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

/**
 * What the smart input understood. [matchedTime] is false when the parser fell back to the
 * default hour, so the UI can say "9:00 — say a time to change it".
 */
data class ParsedReminder(
    val title: String,
    val remindAt: Instant,
    val repeat: ReminderRepeat,
    val matchedTime: Boolean,
)
