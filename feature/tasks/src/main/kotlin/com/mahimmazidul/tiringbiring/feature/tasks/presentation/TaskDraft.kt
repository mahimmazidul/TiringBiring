package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import java.time.Instant

/**
 * A task as the sheet holds it, before it exists: its words, how loudly it asks, the day it is for
 * and how it comes back. One value carries all four so the sheet, the intent and the use case all
 * speak about the same draft rather than four loose arguments that can drift apart.
 */
data class TaskDraft(
    val title: String = "",
    val priority: Priority = Priority.P4,
    val dueAt: Instant? = null,
    val repeat: RepeatRule = RepeatRule.Once,
    val parentTaskId: String? = null,
) {
    /** Blank words are not a task, so the sheet's save button stays asleep. */
    val canSubmit: Boolean get() = title.isNotBlank()
}
