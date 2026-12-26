package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import com.mahimmazidul.tiringbiring.core.domain.model.ParsedReminder
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.util.UUID
import javax.inject.Inject

class CreateReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(parsed: ParsedReminder): String {
        val now = clockProvider.now()
        val reminder = Reminder(
            id = UUID.randomUUID().toString(),
            title = parsed.title,
            remindAt = parsed.remindAt,
            repeat = parsed.repeat,
            createdAt = now,
            updatedAt = now,
        )

        reminderRepository.upsert(reminder)
        alarmScheduler.schedule(reminder)
        return reminder.id
    }
}
