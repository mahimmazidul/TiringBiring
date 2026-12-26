package com.mahimmazidul.tiringbiring.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback

/** Tapping the widget reloads it in place; a stale list is worse than no list. */
class RefreshTasksAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        TodayTasksWidget().update(context, glanceId)
    }
}
