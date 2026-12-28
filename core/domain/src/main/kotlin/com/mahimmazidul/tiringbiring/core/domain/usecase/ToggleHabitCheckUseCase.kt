package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.LocalDate
import javax.inject.Inject

class ToggleHabitCheckUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val clockProvider: ClockProvider,
) {
    /** Ticks today off, or unticks it if it was already ticked. */
    suspend operator fun invoke(habitId: String, checkedToday: Boolean) {
        val day: LocalDate = clockProvider.today()
        habitRepository.setChecked(habitId = habitId, day = day, checked = !checkedToday)
    }
}
