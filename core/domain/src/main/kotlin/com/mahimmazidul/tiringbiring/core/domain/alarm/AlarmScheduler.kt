package com.mahimmazidul.tiringbiring.core.domain.alarm

import com.mahimmazidul.tiringbiring.core.domain.model.Reminder

/**
 * Exact-alarm plumbing. Implementations must degrade gracefully when the user has revoked
 * `SCHEDULE_EXACT_ALARM` — an inexact alarm that still fires is better than a silent one.
 */
interface AlarmScheduler {

    fun schedule(reminder: Reminder)

    fun cancel(reminderId: String)

    /** Called after boot, a timezone change, a clock change or an app update. */
    suspend fun rescheduleAll()

    fun canScheduleExact(): Boolean
}
