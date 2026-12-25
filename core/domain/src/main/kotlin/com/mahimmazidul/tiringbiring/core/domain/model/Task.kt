package com.mahimmazidul.tiringbiring.core.domain.model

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
    val createdAt: Instant,
    val updatedAt: Instant,
)
