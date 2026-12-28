package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.DayOfWeek
import java.time.Instant

data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val dueAt: Instant? = null,
    val priority: Priority = Priority.P4,
    val projectId: String? = null,
    val parentTaskId: String? = null,
    val isCompleted: Boolean = false,
    val completedAt: Instant? = null,
    val sortIndex: Double = 0.0,
    val streakCount: Int = 0,
    /** Days this task comes back on. Empty means it is a one-off, which is most of them. */
    val repeatDays: Set<DayOfWeek> = emptySet(),
    /** Focused milliseconds booked against this task by the timer. Never reset by completing it. */
    val spentMillis: Long = 0,
    val createdAt: Instant,
    val updatedAt: Instant,
)
