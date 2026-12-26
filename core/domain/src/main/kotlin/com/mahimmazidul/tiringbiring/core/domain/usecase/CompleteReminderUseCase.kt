package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import javax.inject.Inject

class CompleteReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
) {
    suspend operator fun invoke(reminderId: String) {
        reminderRepository.setCompleted(reminderId = reminderId, completed = true)
        alarmScheduler.cancel(reminderId)
    }
}
