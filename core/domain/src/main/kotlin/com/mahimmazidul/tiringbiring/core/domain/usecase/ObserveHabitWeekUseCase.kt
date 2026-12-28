package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * The last seven days of every habit, oldest first, plus the streak. A streak counts back from
 * today, but stops counting at yesterday rather than today: a habit you have not ticked yet is
 * not broken until the day is over.
 */
class ObserveHabitWeekUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val clockProvider: ClockProvider,
) {
    operator fun invoke(): Flow<List<HabitWeek>> {
        val today = clockProvider.today()
        val window = dates(today)
        return combine(
            habitRepository.observeHabits(),
            habitRepository.observeChecks(window.first()),
        ) { habits, checks ->
            habits.map { habit ->
                val checked = checks[habit.id].orEmpty()
                HabitWeek(
                    habit = habit,
                    days = window,
                    checked = checked,
                    streak = streak(habit, checked, today),
                )
            }
        }
    }

    private fun dates(today: LocalDate): List<LocalDate> =
        (DAYS_BACK downTo 0).map { back -> today.minusDays(back.toLong()) }

    /**
     * Consecutive scheduled days kept, walking back from today (or yesterday, before the day is
     * over). A day the habit never asked for is stepped over rather than counted.
     */
    private fun streak(habit: Habit, checked: Set<LocalDate>, today: LocalDate): Int {
        var count = 0
        var day = if (today in checked) today else today.minusDays(1)
        while (day !in checked && !habit.isScheduled(day)) {
            day = day.minusDays(1)
        }

        while (habit.isScheduled(day) && day in checked) {
            count++
            day = day.minusDays(1)
            while (!habit.isScheduled(day)) {
                day = day.minusDays(1)
            }
        }
        return count
    }

    private companion object {
        const val DAYS_BACK = 6
    }
}
