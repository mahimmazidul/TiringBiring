package com.mahimmazidul.tiringbiring.core.data.backup

import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitCheckEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.NoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ProjectEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTemplateEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TimerSessionEntity
import kotlinx.serialization.Serializable

/**
 * The on-disk backup format. Entities are serialised as they are stored, which keeps export
 * and import honest: an import restores exactly what a matching export wrote.
 *
 * [version] is here so a future format change can refuse an old file instead of half-reading it.
 * Version 2 adds the board a task lives on — projects, tags and the links between them — and the
 * habits with their ticks. A version 1 file still imports: the new lists simply arrive empty.
 * Version 3 adds the saved task shapes, which are plain rows and travel the same way. Files that
 * belong to a task are not in here: a JSON file cannot carry a photo, so those stay on the phone
 * they were attached to. Version 4 adds the notes, which are the one table in here that is pure
 * prose — an older file still imports and simply arrives with none.
 */
@Serializable
data class BackupFile(
    val version: Int = CURRENT_VERSION,
    val exportedAt: String,
    val tasks: List<TaskEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val tags: List<TagEntity> = emptyList(),
    val taskTags: List<TaskTagEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitChecks: List<HabitCheckEntity> = emptyList(),
    val people: List<PersonEntity> = emptyList(),
    val moments: List<PersonMomentEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val timerSessions: List<TimerSessionEntity> = emptyList(),
    val quotes: List<QuoteEntity> = emptyList(),
    val taskTemplates: List<TaskTemplateEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
) {
    val summary: Int get() = tasks.size + projects.size + tags.size + taskTags.size +
        habits.size + habitChecks.size + people.size + moments.size + reminders.size +
        timerSessions.size + quotes.size + taskTemplates.size + notes.size

    companion object {
        const val CURRENT_VERSION = 4
    }
}
