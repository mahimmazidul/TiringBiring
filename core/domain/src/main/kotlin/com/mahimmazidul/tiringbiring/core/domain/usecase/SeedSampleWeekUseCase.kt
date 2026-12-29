package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.PersonDraft
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

/**
 * Fills an empty app with a week that already looks lived in, so the first thing anyone sees is a
 * board with something on it rather than five empty states. Everything it writes is ordinary data:
 * a task can be ticked, renamed or deleted like any other, and the people it adds can be edited in
 * the same sheet.
 *
 * It writes a handful of rows and returns how many, and it is meant to be pressed once. Pressing it
 * twice on a phone that already has a day in it adds a second copy, which is why the button says
 * what it does.
 */
class SeedSampleWeekUseCase @Inject constructor(
    private val createTask: CreateTaskUseCase,
    private val upsertPerson: UpsertPersonUseCase,
    private val taskRepository: TaskRepository,
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {

    suspend operator fun invoke(): Int {
        // A week is a starting point, not a topping: on a phone that already holds a day of work it
        // writes nothing and says so, rather than doubling everything.
        if (taskRepository.countTasks() > 0 || personRepository.countPeople() > 0) return 0

        val today = clockProvider.today()
        val zone = clockProvider.zone()

        fun at(day: LocalDate, hour: Int, minute: Int = 0) =
            day.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant()

        var written = 0

        // A daily thing, a weekday thing, a cycle, and two one-offs across the fortnight ahead.
        val tasks = listOf(
            Sample("Take the tablets", Priority.P1, at(today, MORNING), RepeatRule.Every(EVERY_DAY)),
            Sample(
                "Water the plants",
                Priority.P3,
                at(today, EVENING),
                RepeatRule.Cycle(on = DAYS_ON, off = DAYS_OFF),
            ),
            Sample(
                "Call Ammu",
                Priority.P1,
                at(today.plusDays(DAY_AFTER_TOMORROW), NIGHT),
                RepeatRule.Weekdays(setOf(DayOfWeek.FRIDAY)),
            ),
            Sample(
                "Draft the Q1 plan",
                Priority.P4,
                at(today.plusDays(TOMORROW), AFTERNOON),
                RepeatRule.Once,
            ),
            Sample(
                "Book the dentist",
                Priority.P2,
                at(today.plusWeeks(NEXT_WEEK), LATE_MORNING),
                RepeatRule.Once,
            ),
        )

        tasks.forEach { sample ->
            val result = createTask(
                title = sample.title,
                priority = sample.priority,
                dueAt = sample.dueAt,
                repeat = sample.repeat,
            )
            if (result.isSuccess) written++
        }

        val people = listOf(
            PersonDraft(
                name = "Ammu",
                relationship = "Mother",
                contactCadenceDays = WEEK_DAYS,
                notes = "Jasmine, and the radio on in the kitchen.",
            ),
            PersonDraft(
                name = "Ayesha",
                relationship = "Old friend",
                contactCadenceDays = MONTH_DAYS,
                notes = "Moved to Chattogram. Ask about the new job.",
            ),
        )

        people.forEach { draft ->
            if (upsertPerson(draft).isSuccess) written++
        }

        return written
    }

    private data class Sample(
        val title: String,
        val priority: Priority,
        val dueAt: Instant,
        val repeat: RepeatRule,
    )

    private companion object {
        const val MORNING = 9
        const val LATE_MORNING = 11
        const val AFTERNOON = 16
        const val EVENING = 18
        const val NIGHT = 20

        const val TOMORROW = 1L
        const val DAY_AFTER_TOMORROW = 2L
        const val NEXT_WEEK = 1L

        const val EVERY_DAY = 1
        const val DAYS_ON = 3
        const val DAYS_OFF = 2

        const val WEEK_DAYS = 7
        const val MONTH_DAYS = 30
    }
}
