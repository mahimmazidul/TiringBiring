package com.mahimmazidul.tiringbiring

import android.app.Application
import com.mahimmazidul.tiringbiring.core.data.notification.NotificationChannels
import com.mahimmazidul.tiringbiring.core.data.worker.MissedTaskScheduler
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TiringBiringApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensure(this)
        MissedTaskScheduler.ensureScheduled(this)
    }
}
