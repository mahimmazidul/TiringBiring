package com.mahimmazidul.tiringbiring.core.domain.model

import java.time.Instant

/**
 * A task shape worth keeping: the same words, the same note, the same priority, written again next
 * week. A template is not a repeating task — the repeating ones already have rules — it is the
 * answer to "I type this every Monday".
 */
data class TaskTemplate(
    val id: String,
    val title: String,
    val notes: String? = null,
    val priority: Priority = Priority.P4,
    val createdAt: Instant,
)
