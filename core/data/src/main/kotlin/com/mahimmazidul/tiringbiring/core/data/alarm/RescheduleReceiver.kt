package com.mahimmazidul.tiringbiring.core.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Alarms do not survive a reboot, a timezone hop, a manual clock change or an app update, so
 * every one of those wakes this receiver and the whole schedule is rebuilt from the database.
 */
@AndroidEntryPoint
class RescheduleReceiver : BroadcastReceiver() {

    @Inject
    lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                alarmScheduler.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }
}
