package com.mahimmazidul.tiringbiring.core.data.di

import com.mahimmazidul.tiringbiring.core.data.preferences.UserSettingsRepository
import com.mahimmazidul.tiringbiring.core.data.backup.BackupRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.HabitRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.NoteRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.PersonMomentRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.PersonRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.ProjectRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.QuoteRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.ReminderRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TagRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TaskAttachmentRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TaskTemplateRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TaskRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TimerRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.VoiceNoteRepositoryImpl
import com.mahimmazidul.tiringbiring.core.domain.backup.BackupRepository
import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.NoteRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.QuoteRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskTemplateRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TimerRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: UserSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindTimerRepository(impl: TimerRepositoryImpl): TimerRepository

    @Binds
    @Singleton
    abstract fun bindPersonRepository(impl: PersonRepositoryImpl): PersonRepository

    @Binds
    @Singleton
    abstract fun bindPersonMomentRepository(impl: PersonMomentRepositoryImpl): PersonMomentRepository

    @Binds
    @Singleton
    abstract fun bindQuoteRepository(impl: QuoteRepositoryImpl): QuoteRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindVoiceNoteRepository(impl: VoiceNoteRepositoryImpl): VoiceNoteRepository

    @Binds
    @Singleton
    abstract fun bindProjectRepository(impl: ProjectRepositoryImpl): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindTagRepository(impl: TagRepositoryImpl): TagRepository

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindTaskAttachmentRepository(
        impl: TaskAttachmentRepositoryImpl,
    ): TaskAttachmentRepository

    @Binds
    @Singleton
    abstract fun bindTaskTemplateRepository(
        impl: TaskTemplateRepositoryImpl,
    ): TaskTemplateRepository
}
