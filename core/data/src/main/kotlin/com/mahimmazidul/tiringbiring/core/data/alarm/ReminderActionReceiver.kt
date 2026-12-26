package com.mahimmazidul.tiringbiring.core.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mahimmazidul.tiringbiring.core.domain.notification.ReminderNotifier
import com.mahimmazidul.tiringbiring.core.domain.usecase.CompleteReminderUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.SnoozeReminderUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** The Snooze and Done buttons on a reminder notification. */
@AndroidEntryPoint
class ReminderActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var completeReminder: CompleteReminderUseCase

    @Inject
    lateinit var snoozeReminder: SnoozeReminderUseCase

    @Inject
    lateinit var reminderNotifier: ReminderNotifier

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: return
        val action = intent.action ?: return
        val pending = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_COMPLETE -> completeReminder(reminderId)
                    ACTION_SNOOZE -> snoozeReminder(reminderId)
                    else -> Unit
                }
                reminderNotifier.cancel(reminderId.hashCode())
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_COMPLETE = "com.mahimmazidul.tiringbiring.action.COMPLETE_REMINDER"
        const val ACTION_SNOOZE = "com.mahimmazidul.tiringbiring.action.SNOOZE_REMINDER"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
    }
}
