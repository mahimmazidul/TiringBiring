package com.mahimmazidul.tiringbiring.core.data.worker

import android.content.Context
import com.mahimmazidul.tiringbiring.core.domain.notification.ReminderNotifier
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveMissedTasksUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Workers are constructed by WorkManager, not by Hilt, so their few dependencies come through
 * an entry point instead of a worker factory that would also need wiring into Application.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface MissedTaskEntryPoint {

    fun observeMissedTasks(): ObserveMissedTasksUseCase

    fun reminderNotifier(): ReminderNotifier
}

object MissedTaskDependencies {

    fun from(context: Context): MissedTaskEntryPoint =
        EntryPointAccessors.fromApplication(context, MissedTaskEntryPoint::class.java)
}
