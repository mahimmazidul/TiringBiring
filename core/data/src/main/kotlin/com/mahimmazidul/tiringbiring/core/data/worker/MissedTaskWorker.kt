package com.mahimmazidul.tiringbiring.core.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first

/**
 * Daily sweep that turns overdue tasks into a single grouped notification. It deliberately
 * runs at most once a day: a reminder that repeats every hour becomes noise nobody reads.
 */
class MissedTaskWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dependencies = MissedTaskDependencies.from(applicationContext)
        val missed = dependencies.observeMissedTasks().invoke().first()

        if (missed.isNotEmpty()) {
            dependencies.reminderNotifier().notifyMissedTasks(missed)
        }

        return Result.success()
    }

    companion object {
        const val NAME = "missed-task-sweep"
    }
}
