package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SeedSampleWeekUseCaseTest {

    private val fixedInstant = Instant.parse("2026-12-29T10:00:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))

    private val taskRepository: TaskRepository = mockk(relaxed = true)
    private val personRepository: PersonRepository = mockk(relaxed = true)

    private fun useCase() = SeedSampleWeekUseCase(
        createTask = CreateTaskUseCase(taskRepository, clockProvider),
        upsertPerson = UpsertPersonUseCase(personRepository, clockProvider),
        taskRepository = taskRepository,
        personRepository = personRepository,
        clockProvider = clockProvider,
    )

    @Test
    fun `it writes nothing once the phone holds a day of work`() = runTest {
        coEvery { taskRepository.countTasks() } returns 1

        val written = useCase()()

        assertThat(written).isEqualTo(0)
        coVerify(exactly = 0) { taskRepository.upsert(any()) }
        coVerify(exactly = 0) { personRepository.upsert(any()) }
    }

    @Test
    fun `a person on the phone is enough to leave it alone`() = runTest {
        coEvery { personRepository.countPeople() } returns 1

        val written = useCase()()

        assertThat(written).isEqualTo(0)
        coVerify(exactly = 0) { taskRepository.upsert(any()) }
    }

    @Test
    fun `writes five tasks and two people`() = runTest {
        val tasks = mutableListOf<Task>()
        coEvery { taskRepository.upsert(capture(tasks)) } returns Unit
        coEvery { taskRepository.countTasks() } returns 0

        val people = mutableListOf<Person>()
        coEvery { personRepository.upsert(capture(people)) } returns Unit

        val written = useCase()()

        assertThat(written).isEqualTo(7)
        assertThat(tasks).hasSize(5)
        assertThat(people).hasSize(2)
    }

    @Test
    fun `the sample week repeats in three different ways`() = runTest {
        val tasks = mutableListOf<Task>()
        coEvery { taskRepository.upsert(capture(tasks)) } returns Unit
        coEvery { taskRepository.countTasks() } returns 0

        useCase()()

        val rules = tasks.map { task -> task.repeat }
        assertThat(rules).contains(RepeatRule.Every(1))
        assertThat(rules).contains(RepeatRule.Cycle(on = 3, off = 2))
        assertThat(rules.any { rule -> rule is RepeatRule.Weekdays }).isTrue()
    }

    @Test
    fun `every task lands on a day, so the calendar has something to draw`() = runTest {
        val tasks = mutableListOf<Task>()
        coEvery { taskRepository.upsert(capture(tasks)) } returns Unit
        coEvery { taskRepository.countTasks() } returns 0

        useCase()()

        assertThat(tasks).isNotEmpty()
        assertThat(tasks.all { task -> task.dueAt != null }).isTrue()
    }

    @Test
    fun `it writes through the same use cases the rest of the app uses`() = runTest {
        coEvery { taskRepository.countTasks() } returns 0

        useCase()()

        coVerify(exactly = 5) { taskRepository.upsert(any()) }
        coVerify(exactly = 2) { personRepository.upsert(any()) }
        coVerify(exactly = 0) { personRepository.delete(any()) }
    }

    @Test
    fun `a person arriving from the sample still carries the draft it was given`() = runTest {
        val people = mutableListOf<Person>()
        coEvery { personRepository.upsert(capture(people)) } returns Unit
        coEvery { taskRepository.countTasks() } returns 0

        useCase()()

        val ammu = people.first { person -> person.name == "Ammu" }
        assertThat(ammu.relationship).isEqualTo("Mother")
        assertThat(ammu.contactCadenceDays).isEqualTo(7)
    }
}
