package com.mahimmazidul.tiringbiring.core.data.di

import com.mahimmazidul.tiringbiring.core.data.preferences.UserSettingsRepository
import com.mahimmazidul.tiringbiring.core.data.repository.PersonRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TaskRepositoryImpl
import com.mahimmazidul.tiringbiring.core.data.repository.TimerRepositoryImpl
import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TimerRepository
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
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindTimerRepository(impl: TimerRepositoryImpl): TimerRepository

    @Binds
    @Singleton
    abstract fun bindPersonRepository(impl: PersonRepositoryImpl): PersonRepository
}
