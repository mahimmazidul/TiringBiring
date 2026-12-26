package com.mahimmazidul.tiringbiring.widget

import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveOpenTasksUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * A widget is created by the launcher, not by Hilt, so the receiver cannot be injected. This
 * entry point is the one door between the two: nothing else about the app leaks into the widget.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface TasksWidgetEntryPoint {
    fun observeOpenTasks(): ObserveOpenTasksUseCase
}
