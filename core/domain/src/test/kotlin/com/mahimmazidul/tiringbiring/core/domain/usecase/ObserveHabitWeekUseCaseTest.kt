package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.every
import io.mockk.mockk
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * The week is seven dots and a count. What the count means for a habit that only asks for some
 * days is the whole point of this file: a Tuesday that was never asked for must not break a
 * Mon-Wed-Fri streak.
 */
class ObserveHabitWeekUseCaseTest {

    private val today = LocalDate.of(2026, 12, 25)
    private val clockProvider: ClockProvider =
        SystemClockProvider(
            Clock.fixed(Instant.parse("2026-12-25T04:30:00Z"), ZoneId.of("Asia/Dhaka")),
        )
    private val habitRepository: HabitRepository = mockk(relaxed = true)
    private val useCase = ObserveHabitWeekUseCase(
        habitRepository = habitRepository,
        clockProvider = clockProvider,
    )

    @Test
    fun `the window is seven days and ends today`() = runTest {
        stub(habit(), emptySet())

        val week = useCase().first().single()

        assertThat(week.days).hasSize(7)
        assertThat(week.days.last()).isEqualTo(today)
        assertThat(week.days.first()).isEqualTo(today.minusDays(6))
    }

    @Test
    fun `an every-day habit counts the three days it was kept`() = runTest {
        stub(
            habit(),
            setOf(today, today.minusDays(1), today.minusDays(2)),
        )

        val week = useCase().first().single()

        assertThat(week.streak).isEqualTo(3)
        assertThat(week.isCheckedToday()).isTrue()
    }

    @Test
    fun `a day not yet ticked does not break the run until it is over`() = runTest {
        stub(habit(), setOf(today.minusDays(1), today.minusDays(2)))

        val week = useCase().first().single()

        assertThat(week.streak).isEqualTo(2)
        assertThat(week.isCheckedToday()).isFalse()
    }

    @Test
    fun `a tuesday the habit never asked for is stepped over, not counted`() = runTest {
        // Mon, Wed, Fri only. 2026-12-25 is a Friday; Mon 21st and Wed 23rd were both kept.
        val weekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        stub(habit(days = weekdays), setOf(today, today.minusDays(2), today.minusDays(4)))

        val week = useCase().first().single()

        assertThat(week.streak).isEqualTo(3)
    }

    @Test
    fun `today is a rest day when the habit does not ask for it`() = runTest {
        stub(habit(days = setOf(DayOfWeek.MONDAY)), emptySet())

        val week = useCase().first().single()

        assertThat(week.isRestingToday()).isTrue()
        assertThat(week.isRestDay(today.minusDays(1))).isTrue()
        assertThat(week.streak).isEqualTo(0)
    }

    private fun stub(habit: Habit, checked: Set<LocalDate>) {
        every { habitRepository.observeHabits() } returns flowOf(listOf(habit))
        every { habitRepository.observeChecks(any()) } returns
            flowOf(mapOf(habit.id to checked))
    }

    private fun habit(days: Set<DayOfWeek> = emptySet()): Habit = Habit(
        id = HABIT_ID,
        name = "Walk",
        days = days,
        createdAt = Instant.parse("2026-12-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-12-01T00:00:00Z"),
    )

    private companion object {
        const val HABIT_ID = "habit-1"
    }
}
