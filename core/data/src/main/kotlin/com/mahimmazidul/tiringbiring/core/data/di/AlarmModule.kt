package com.mahimmazidul.tiringbiring.core.data.di

import com.mahimmazidul.tiringbiring.core.data.alarm.AlarmSchedulerImpl
import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AlarmModule {

    @Binds
    @Singleton
    abstract fun bindAlarmScheduler(impl: AlarmSchedulerImpl): AlarmScheduler
}
