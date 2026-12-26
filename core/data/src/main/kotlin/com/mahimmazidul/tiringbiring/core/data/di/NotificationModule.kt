package com.mahimmazidul.tiringbiring.core.data.di

import com.mahimmazidul.tiringbiring.core.data.notification.ReminderNotifierImpl
import com.mahimmazidul.tiringbiring.core.data.notification.TimerNotifierImpl
import com.mahimmazidul.tiringbiring.core.domain.notification.ReminderNotifier
import com.mahimmazidul.tiringbiring.core.domain.notification.TimerNotifier
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    @Singleton
    abstract fun bindTimerNotifier(impl: TimerNotifierImpl): TimerNotifier

    @Binds
    @Singleton
    abstract fun bindReminderNotifier(impl: ReminderNotifierImpl): ReminderNotifier
}
