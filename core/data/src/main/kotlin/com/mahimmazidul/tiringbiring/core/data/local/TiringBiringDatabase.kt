package com.mahimmazidul.tiringbiring.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mahimmazidul.tiringbiring.core.data.local.dao.AppMetaDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ReminderDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TimerSessionDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.VoiceNoteDao
import com.mahimmazidul.tiringbiring.core.data.local.entity.AppMetaEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonMomentEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.QuoteEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.ReminderEntity
import com.mahimmazidul.tiringbiring.core.data.local.entity.TaskEntity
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
    ],
    version = TiringBiringDatabase.VERSION,
    exportSchema = true,
)
abstract class TiringBiringDatabase : RoomDatabase() {

    abstract fun appMetaDao(): AppMetaDao

    abstract fun taskDao(): TaskDao

    abstract fun timerSessionDao(): TimerSessionDao

    abstract fun personDao(): PersonDao

    abstract fun personMomentDao(): PersonMomentDao

    abstract fun quoteDao(): QuoteDao

    abstract fun reminderDao(): ReminderDao

    abstract fun voiceNoteDao(): VoiceNoteDao

    companion object {
        const val NAME = "tiringbiring.db"
        const val VERSION = 6
    }
}
