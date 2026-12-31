package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mahimmazidul.tiringbiring.core.data.local.dao.AppMetaDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.HabitDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.NoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ProjectDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ReminderDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TagDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskExtrasDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TimerSessionDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.VoiceNoteDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.AppMetaEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitCheckEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.HabitEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ProjectEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskAttachmentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTagEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskTemplateEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.NoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TimerSessionEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.VoiceNoteEntity

@Database(
    entities = [
        AppMetaEntity::class,
        TaskEntity::class,
        TimerSessionEntity::class,
        PersonEntity::class,
        PersonMomentEntity::class,
        QuoteEntity::class,
        ReminderEntity::class,
        VoiceNoteEntity::class,
        ProjectEntity::class,
        TagEntity::class,
        TaskTagEntity::class,
        HabitEntity::class,
        HabitCheckEntity::class,
        TaskAttachmentEntity::class,
        TaskTemplateEntity::class,
        NoteEntity::class,
    ],
    version = TiringBiringDatabase.VERSION,
    exportSchema = true,
)
abstract class TiringBiringDatabase : RoomDatabase() {

    abstract fun appMetaDao(): AppMetaDao

    abstract fun noteDao(): NoteDao

    abstract fun taskDao(): TaskDao

    abstract fun timerSessionDao(): TimerSessionDao

    abstract fun personDao(): PersonDao

    abstract fun personMomentDao(): PersonMomentDao

    abstract fun quoteDao(): QuoteDao

    abstract fun reminderDao(): ReminderDao

    abstract fun voiceNoteDao(): VoiceNoteDao

    abstract fun projectDao(): ProjectDao

    abstract fun tagDao(): TagDao

    abstract fun habitDao(): HabitDao

    abstract fun taskExtrasDao(): TaskExtrasDao

    companion object {
        const val NAME = "tiringbiring.db"
        const val VERSION = 12
    }
}
