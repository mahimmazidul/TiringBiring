package com.mahimmazidul.tiringbiring.core.data.di

import android.content.Context
import androidx.room.Room
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_10_11
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_11_12
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_1_2
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_2_3
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_3_4
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_4_5
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_5_6
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_6_7
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_7_8
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_8_9
import com.mahimmazidul.tiringbiring.core.data.local.MIGRATION_9_10
import com.mahimmazidul.tiringbiring.core.data.local.TiringBiringDatabase
import com.mahimmazidul.tiringbiring.core.data.local.dao.AppMetaDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.NoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.PersonMomentDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.QuoteDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ReminderDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TaskExtrasDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TimerSessionDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.VoiceNoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): TiringBiringDatabase = Room.databaseBuilder(
        context,
        TiringBiringDatabase::class.java,
        TiringBiringDatabase.NAME,
    ).addMigrations(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
        MIGRATION_7_8,
        MIGRATION_8_9,
        MIGRATION_9_10,
        MIGRATION_10_11,
        MIGRATION_11_12,
        )
        .build()

    @Provides
    fun provideAppMetaDao(database: TiringBiringDatabase): AppMetaDao = database.appMetaDao()

    @Provides
    fun provideNoteDao(database: TiringBiringDatabase): NoteDao = database.noteDao()

    @Provides
    fun provideTaskDao(database: TiringBiringDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideTimerSessionDao(database: TiringBiringDatabase): TimerSessionDao = database.timerSessionDao()

    @Provides
    fun providePersonDao(database: TiringBiringDatabase): PersonDao = database.personDao()

    @Provides
    fun providePersonMomentDao(database: TiringBiringDatabase): PersonMomentDao =
        database.personMomentDao()

    @Provides
    fun provideQuoteDao(database: TiringBiringDatabase): QuoteDao = database.quoteDao()

    @Provides
    fun provideReminderDao(database: TiringBiringDatabase): ReminderDao = database.reminderDao()

    @Provides
    fun provideVoiceNoteDao(database: TiringBiringDatabase): VoiceNoteDao = database.voiceNoteDao()

    @Provides
    fun provideTaskExtrasDao(database: TiringBiringDatabase): TaskExtrasDao = database.taskExtrasDao()
}
