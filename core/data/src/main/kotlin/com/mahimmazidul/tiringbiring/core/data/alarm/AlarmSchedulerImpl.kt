package com.mahimmazidul.tiringbiring.core.data.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Uses an exact alarm when the platform allows one and falls back to an inexact alarm
 * otherwise, which is what keeps reminders working after the user revokes
 * `SCHEDULE_EXACT_ALARM` or on OEM builds that ignore it.
 */
@Singleton
class AlarmSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderRepository: ReminderRepository,
    private val clockProvider: ClockProvider,
) : AlarmScheduler {

    private val alarmManager: AlarmManager? = context.getSystemService(AlarmManager::class.java)

    override fun schedule(reminder: Reminder) {
        val manager = alarmManager ?: return
        val triggerAt = nextTriggerMillis(reminder)
        val pendingIntent = fireIntent(reminder.id)

        val armed = if (canScheduleExact()) {
            runCatching {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }.isSuccess
        } else {
            false
        }

        if (!armed) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    override fun cancel(reminderId: String) {
        val manager = alarmManager ?: return
        manager.cancel(fireIntent(reminderId))
    }

    override suspend fun rescheduleAll() {
        reminderRepository.listAll()
            .filterNot(Reminder::isCompleted)
            .forEach(::schedule)
    }

    override fun canScheduleExact(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }

    /**
     * A repeating reminder may have missed several firings while the phone was off, so the
     * next trigger is rolled forward until it is in the future rather than firing a backlog.
     */
    private fun nextTriggerMillis(reminder: Reminder): Long {
        val now = clockProvider.now()
        var next: Instant = reminder.remindAt

        while (next.isBefore(now) && reminder.repeat.isRepeating) {
            next = reminder.repeat.nextAfter(next, clockProvider.zone()) ?: break
        }

        return next.toEpochMilli()
    }

    private fun fireIntent(reminderId: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderReceiver.ACTION_FIRE_REMINDER)
            .putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)

        return PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
