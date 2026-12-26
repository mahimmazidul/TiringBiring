package com.mahimmazidul.tiringbiring.core.domain.notification

import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task

interface ReminderNotifier {

    fun notifyReminder(reminder: Reminder)

    fun notifyMissedTasks(tasks: List<Task>)

    fun cancel(notificationId: Int)
}
