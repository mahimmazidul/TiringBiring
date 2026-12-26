package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.MissedTaskEngine
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Tasks whose due date has already passed in the user's timezone. */
class ObserveMissedTasksUseCase @Inject constructor(
    private val observeOpenTasks: ObserveOpenTasksUseCase,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<List<Task>> = observeOpenTasks().map { tasks ->
        MissedTaskEngine.missed(
            tasks = tasks,
            today = clockProvider.today(),
            zone = clockProvider.zone(),
        )
    }
}
