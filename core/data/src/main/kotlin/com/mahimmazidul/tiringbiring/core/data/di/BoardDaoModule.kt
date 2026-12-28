package com.mahimmazidul.tiringbiring.core.data.di

import com.mahimmazidul.tiringbiring.core.data.local.TiringBiringDatabase
import com.mahimmazidul.tiringbiring.core.data.local.dao.HabitDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.ProjectDao
import com.mahimmazidul.tiringbiring.core.data.local.dao.TagDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * The three tables the board and the habits share. They live in a module of their own so the
 * database module stays a database module and no object grows past eleven write-once providers.
 */
@Module
@InstallIn(SingletonComponent::class)
object BoardDaoModule {

    @Provides
    fun provideProjectDao(database: TiringBiringDatabase): ProjectDao = database.projectDao()

    @Provides
    fun provideTagDao(database: TiringBiringDatabase): TagDao = database.tagDao()

    @Provides
    fun provideHabitDao(database: TiringBiringDatabase): HabitDao = database.habitDao()
}
