package com.mahimmazidul.tiringbiring.core.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import com.mahimmazidul.tiringbiring.core.domain.notification.ReminderNotifier
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Fires when an alarm goes off: post the notification, then either advance a repeating
 * reminder to its next occurrence or close out a one-off.
 */
@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var reminderRepository: ReminderRepository

    @Inject
    lateinit var alarmScheduler: AlarmScheduler

    @Inject
    lateinit var reminderNotifier: ReminderNotifier

    @Inject
    lateinit var clockProvider: ClockProvider

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: return
        val pending = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                deliver(reminderId)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun deliver(reminderId: String) {
        val reminder = reminderRepository.findById(reminderId) ?: return
        if (reminder.isCompleted) return

        reminderNotifier.notifyReminder(reminder)

        val next = reminder.repeat.nextAfter(clockProvider.now(), clockProvider.zone())
        if (next == null) {
            reminderRepository.setCompleted(reminderId = reminderId, completed = true)
            return
        }

        val advanced = reminder.copy(remindAt = next, updatedAt = clockProvider.now())
        reminderRepository.upsert(advanced)
        alarmScheduler.schedule(advanced)
    }

    companion object {
        const val ACTION_FIRE_REMINDER = "com.mahimmazidul.tiringbiring.action.FIRE_REMINDER"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
    }
}
