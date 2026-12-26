package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Pushes a reminder [minutes] into the future and re-arms the alarm. A snooze is measured
 * from now, not from the original time, so a reminder found hours late still gives the user
 * a full grace period.
 */
class SnoozeReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(reminderId: String, minutes: Long = DEFAULT_SNOOZE_MINUTES) {
        val reminder = reminderRepository.findById(reminderId) ?: return
        val now = clockProvider.now()

        val snoozed = reminder.copy(
            remindAt = now.plus(minutes, ChronoUnit.MINUTES),
            updatedAt = now,
        )

        reminderRepository.upsert(snoozed)
        alarmScheduler.schedule(snoozed)
    }

    companion object {
        const val DEFAULT_SNOOZE_MINUTES = 10L
    }
}
