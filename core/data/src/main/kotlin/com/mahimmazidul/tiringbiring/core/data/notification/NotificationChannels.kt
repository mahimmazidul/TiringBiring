package com.mahimmazidul.tiringbiring.core.data.notification

import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import com.mahimmazidul.tiringbiring.core.data.R

object NotificationChannels {

    const val TASKS = "CHANNEL_TASKS"
    const val TIMERS = "CHANNEL_TIMERS"
    const val PEOPLE = "CHANNEL_PEOPLE"
    const val QUOTES = "CHANNEL_QUOTES"
    const val REMINDERS = "CHANNEL_REMINDERS"
    const val SYSTEM = "CHANNEL_SYSTEM"

    fun ensure(context: Context) {
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannelsCompat(
            listOf(
                channel(context, TASKS, R.string.channel_tasks_name, R.string.channel_tasks_description),
                channel(context, TIMERS, R.string.channel_timers_name, R.string.channel_timers_description),
                channel(context, PEOPLE, R.string.channel_people_name, R.string.channel_people_description),
                channel(
                    context = context,
                    id = QUOTES,
                    nameRes = R.string.channel_quotes_name,
                    descriptionRes = R.string.channel_quotes_description,
                    importance = NotificationManagerCompat.IMPORTANCE_LOW,
                ),
                channel(
                    context = context,
                    id = REMINDERS,
                    nameRes = R.string.channel_reminders_name,
                    descriptionRes = R.string.channel_reminders_description,
                ),
                channel(context, SYSTEM, R.string.channel_system_name, R.string.channel_system_description),
            ),
        )
    }

    private fun channel(
        context: Context,
        id: String,
        nameRes: Int,
        descriptionRes: Int,
        importance: Int = NotificationManagerCompat.IMPORTANCE_DEFAULT,
    ): NotificationChannelCompat = NotificationChannelCompat.Builder(id, importance)
        .setName(context.getString(nameRes))
        .setDescription(context.getString(descriptionRes))
        .build()
}
