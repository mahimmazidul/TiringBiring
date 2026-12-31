package com.mahimmazidul.tiringbiring.core.data.di

import com.mahimmazidul.tiringbiring.core.data.local.TiringBiringDatabase
import com.mahimmazidul.tiringbiring.core.data.local.dao.NoteDao
import com.mahimmazidul.tiringbiring.core.data.repository.NoteRepositoryImpl
import com.mahimmazidul.tiringbiring.core.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Notes get their own pair of providers rather than another line in two files that were already at
 * their own ceilings. The two lists that had to grow for every table — one for DAOs, one for
 * repository bindings — are what a table costs; naming that here keeps the cost visible instead of
 * hiding it in a threshold.
 */
@Module
@InstallIn(SingletonComponent::class)
object NotesDatabaseModule {

    @Provides
    fun provideNoteDao(database: TiringBiringDatabase): NoteDao = database.noteDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NotesBindingsModule {

    @Binds
    @Singleton
    abstract fun bindNoteRepository(implementation: NoteRepositoryImpl): NoteRepository
}
