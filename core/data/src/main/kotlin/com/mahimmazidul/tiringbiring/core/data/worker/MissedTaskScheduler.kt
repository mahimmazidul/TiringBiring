package com.mahimmazidul.tiringbiring.core.data.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Keeps one daily sweep queued. `KEEP` means the existing schedule survives app restarts
 * instead of being rebuilt on every cold start.
 */
object MissedTaskScheduler {

    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<MissedTaskWorker>(SWEEP_INTERVAL_HOURS, TimeUnit.HOURS)
            .build()

        runCatching {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                MissedTaskWorker.NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }

    private const val SWEEP_INTERVAL_HOURS = 24L
}
