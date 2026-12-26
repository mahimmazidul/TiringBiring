package com.mahimmazidul.tiringbiring.core.data.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Every notification opens the app on the screen it is about. The activity reads the
 * destination extra and routes accordingly, so a tap never lands on the dashboard by accident.
 */
object NotificationIntents {

    fun openApp(context: Context, destination: String): PendingIntent {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent()

        val intent = launchIntent
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(NotificationDestinations.EXTRA_DESTINATION, destination)

        return PendingIntent.getActivity(
            context,
            destination.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
