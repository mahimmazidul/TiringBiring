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
import java.time.ZoneId
import javax.inject.Inject

/**
 * Fills an empty app with a week that already looks lived in, so the first thing anyone sees is a
 * board with something on it rather than five empty states. Everything it writes is ordinary data:
 * a task can be ticked, renamed or deleted like any other, and the people it adds can be edited in
 * the same sheet.
 *
 * It writes a handful of rows and returns how many. On a phone that already holds a day of work it
 * writes nothing at all — a week is a starting point, not a topping — and the zero is the answer.
 */
class SeedSampleWeekUseCase @Inject constructor(
    private val createTask: CreateTaskUseCase,
    private val upsertPerson: UpsertPersonUseCase,
    private val taskRepository: TaskRepository,
    private val personRepository: PersonRepository,
    private val clockProvider: ClockProvider,
) {

    suspend operator fun invoke(): Int {
        if (taskRepository.countTasks() > 0 || personRepository.countPeople() > 0) return 0

        val today = clockProvider.today()
        val zone = clockProvider.zone()

        val tasks = sampleTasks(today, zone).count { sample -> write(sample).isSuccess }
        val people = samplePeople().count { draft -> upsertPerson(draft).isSuccess }

        return tasks + people
    }

    private suspend fun write(sample: Sample): Result<String> = createTask(
        title = sample.title,
        priority = sample.priority,
        dueAt = sample.dueAt,
        repeat = sample.repeat,
    )

    /** A daily thing, a cycle, a weekday, and two one-offs across the fortnight ahead. */
    private fun sampleTasks(today: LocalDate, zone: ZoneId): List<Sample> = listOf(
        Sample("Take the tablets", Priority.P1, at(today, MORNING, zone), RepeatRule.Every(EVERY_DAY)),
        Sample(
            "Water the plants",
            Priority.P3,
            at(today, EVENING, zone),
            RepeatRule.Cycle(on = DAYS_ON, off = DAYS_OFF),
        ),
        Sample(
            "Call Ammu",
            Priority.P1,
            at(today.plusDays(DAY_AFTER_TOMORROW), NIGHT, zone),
            RepeatRule.Weekdays(setOf(DayOfWeek.FRIDAY)),
        ),
        Sample(
            "Draft the Q1 plan",
            Priority.P4,
            at(today.plusDays(TOMORROW), AFTERNOON, zone),
            RepeatRule.Once,
        ),
        Sample(
            "Book the dentist",
            Priority.P2,
            at(today.plusWeeks(NEXT_WEEK), LATE_MORNING, zone),
            RepeatRule.Once,
        ),
    )

    private fun samplePeople(): List<PersonDraft> = listOf(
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

    private fun at(day: LocalDate, hour: Int, zone: ZoneId): Instant =
        day.atTime(LocalTime.of(hour, MINUTE_ZERO)).atZone(zone).toInstant()

    private data class Sample(
        val title: String,
        val priority: Priority,
        val dueAt: Instant,
        val repeat: RepeatRule,
    )

    private companion object {
        const val MINUTE_ZERO = 0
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
