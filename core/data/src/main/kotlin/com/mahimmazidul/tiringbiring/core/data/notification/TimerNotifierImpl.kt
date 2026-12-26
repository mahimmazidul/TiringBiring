package com.mahimmazidul.tiringbiring.core.data.notification

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mahimmazidul.tiringbiring.core.data.R
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.notification.TimerNotifier
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerNotifierImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : TimerNotifier {

    // The runtime guard below mirrors the platform permission check, which lint
    // cannot see through on its own.
    @SuppressLint("MissingPermission")
    override fun onPhaseFinished(phase: PomodoroPhase, completedFocusSessions: Int) {
        if (!canPostNotifications()) return

        val notification = NotificationCompat.Builder(context, NotificationChannels.TIMERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(
                context.getString(
                    if (phase == PomodoroPhase.FOCUS) {
                        R.string.timer_notification_focus_title
                    } else {
                        R.string.timer_notification_break_title
                    },
                ),
            )
            .setContentText(context.getString(R.string.timer_notification_body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setNumber(completedFocusSessions)
            .setContentIntent(NotificationIntents.openApp(context, NotificationDestinations.TIMERS))
            .addAction(
                R.drawable.ic_notification,
                context.getString(R.string.timer_action_open),
                NotificationIntents.openApp(context, NotificationDestinations.TIMERS),
            )
            .build()

        NotificationManagerCompat.from(context).notify(phaseNotificationId(phase), notification)
    }

    private fun canPostNotifications(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun phaseNotificationId(phase: PomodoroPhase): Int = when (phase) {
        PomodoroPhase.FOCUS -> FOCUS_NOTIFICATION_ID
        PomodoroPhase.SHORT_BREAK -> SHORT_BREAK_NOTIFICATION_ID
        PomodoroPhase.LONG_BREAK -> LONG_BREAK_NOTIFICATION_ID
    }

    private companion object {
        const val FOCUS_NOTIFICATION_ID = 1001
        const val SHORT_BREAK_NOTIFICATION_ID = 1002
        const val LONG_BREAK_NOTIFICATION_ID = 1003
    }
}
