package com.mahimmazidul.tiringbiring.core.data.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mahimmazidul.tiringbiring.core.data.R
import com.mahimmazidul.tiringbiring.core.data.alarm.ReminderActionReceiver
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.notification.ReminderNotifier
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderNotifierImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReminderNotifier {

    @SuppressLint("MissingPermission")
    override fun notifyReminder(reminder: Reminder) {
        if (!canPostNotifications()) return

        val notification = NotificationCompat.Builder(context, NotificationChannels.REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(context.getString(R.string.reminder_notification_body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(NotificationIntents.openApp(context, NotificationDestinations.REMINDERS))
            .addAction(
                R.drawable.ic_notification,
                context.getString(R.string.reminder_action_snooze),
                actionIntent(reminder.id, ReminderActionReceiver.ACTION_SNOOZE),
            )
            .addAction(
                R.drawable.ic_notification,
                context.getString(R.string.reminder_action_done),
                actionIntent(reminder.id, ReminderActionReceiver.ACTION_COMPLETE),
            )
            .build()

        NotificationManagerCompat.from(context).notify(reminder.id.hashCode(), notification)
    }

    @SuppressLint("MissingPermission")
    override fun notifyMissedTasks(tasks: List<Task>) {
        if (tasks.isEmpty() || !canPostNotifications()) return

        val inbox = NotificationCompat.InboxStyle()
        tasks.take(MAX_INBOX_LINES).forEach { task ->
            inbox.addLine(context.getString(R.string.missed_task_line, task.title))
        }
        if (tasks.size > MAX_INBOX_LINES) {
            inbox.setSummaryText(context.getString(R.string.missed_task_more, tasks.size - MAX_INBOX_LINES))
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.TASKS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.missed_task_title))
            .setContentText(context.getString(R.string.missed_task_body, tasks.size))
            .setStyle(inbox)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setGroup(GROUP_MISSED)
            .setContentIntent(NotificationIntents.openApp(context, NotificationDestinations.TASKS))
            .build()

        val summary = NotificationCompat.Builder(context, NotificationChannels.TASKS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.missed_task_title))
            .setContentText(context.getString(R.string.missed_task_body, tasks.size))
            .setGroup(GROUP_MISSED)
            .setGroupSummary(true)
            .setAutoCancel(true)
            .setContentIntent(NotificationIntents.openApp(context, NotificationDestinations.TASKS))
            .build()

        val manager = NotificationManagerCompat.from(context)
        manager.notify(MISSED_NOTIFICATION_ID, notification)
        manager.notify(MISSED_SUMMARY_ID, summary)
    }

    override fun cancel(notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    private fun actionIntent(reminderId: String, action: String): PendingIntent {
        val intent = Intent(context, ReminderActionReceiver::class.java)
            .setAction(action)
            .putExtra(ReminderActionReceiver.EXTRA_REMINDER_ID, reminderId)

        return PendingIntent.getBroadcast(
            context,
            reminderId.hashCode() + action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun canPostNotifications(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private companion object {
        const val GROUP_MISSED = "group_missed_tasks"
        const val MISSED_NOTIFICATION_ID = 2001
        const val MISSED_SUMMARY_ID = 2002
        const val MAX_INBOX_LINES = 5
    }
}
