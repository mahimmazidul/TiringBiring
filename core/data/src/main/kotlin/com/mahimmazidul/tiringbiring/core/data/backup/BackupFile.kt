package com.mahimmazidul.tiringbiring.core.data.backup

import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TimerSessionEntity
import kotlinx.serialization.Serializable

/**
 * The on-disk backup format. Entities are serialised as they are stored, which keeps export
 * and import honest: an import restores exactly what a matching export wrote.
 *
 * [version] is here so a future format change can refuse an old file instead of half-reading it.
 */
@Serializable
data class BackupFile(
    val version: Int = CURRENT_VERSION,
    val exportedAt: String,
    val tasks: List<TaskEntity> = emptyList(),
    val people: List<PersonEntity> = emptyList(),
    val moments: List<PersonMomentEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val timerSessions: List<TimerSessionEntity> = emptyList(),
    val quotes: List<QuoteEntity> = emptyList(),
) {
    val summary: Int get() = tasks.size + people.size + moments.size + reminders.size +
        timerSessions.size + quotes.size

    companion object {
        const val CURRENT_VERSION = 1
    }
}
