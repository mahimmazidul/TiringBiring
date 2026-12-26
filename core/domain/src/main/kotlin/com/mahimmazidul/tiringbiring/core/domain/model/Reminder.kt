package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

data class Reminder(
    val id: String,
    val title: String,
    val remindAt: Instant,
    val repeat: ReminderRepeat = ReminderRepeat.NONE,
    val taskId: String? = null,
    val isCompleted: Boolean = false,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    fun isOverdue(now: Instant): Boolean = !isCompleted && remindAt.isBefore(now)
}
