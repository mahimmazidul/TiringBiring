package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.repository.HabitRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.ProjectRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ManageBoardUseCaseTest {

    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))
    private val habitRepository: HabitRepository = mockk(relaxed = true)
    private val tagRepository: TagRepository = mockk(relaxed = true)
    private val projectRepository: ProjectRepository = mockk(relaxed = true)

    private val useCase = ManageBoardUseCase(
        habitRepository = habitRepository,
        tagRepository = tagRepository,
        projectRepository = projectRepository,
        clockProvider = clockProvider,
    )

    @Test
    fun `a habit is created trimmed and stamped from the clock`() = runTest {
        val saved = slot<Habit>()

        val id = useCase.createHabit("  Read 20 pages  ")

        coVerify { habitRepository.upsert(capture(saved)) }
        assertThat(id).isNotNull()
        assertThat(saved.captured.name).isEqualTo("Read 20 pages")
        assertThat(saved.captured.createdAt).isEqualTo(fixedInstant)
        assertThat(saved.captured.updatedAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `a blank habit name never reaches storage`() = runTest {
        val id = useCase.createHabit("   ")

        assertThat(id).isNull()
        coVerify(exactly = 0) { habitRepository.upsert(any()) }
    }

    @Test
    fun `deleting a habit hands the id to the repository`() = runTest {
        useCase.deleteHabit(HABIT_ID)

        coVerify { habitRepository.delete(HABIT_ID) }
    }

    @Test
    fun `renaming a tag keeps its tint and takes the new word`() = runTest {
        val saved = slot<Tag>()

        useCase.renameTag(tag(), "  Errand  ")

        coVerify { tagRepository.upsert(capture(saved)) }
        assertThat(saved.captured.name).isEqualTo("Errand")
        assertThat(saved.captured.tint).isEqualTo(TINT)
        assertThat(saved.captured.updatedAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `a blank tag name is ignored rather than written`() = runTest {
        useCase.renameTag(tag(), "  ")

        coVerify(exactly = 0) { tagRepository.upsert(any()) }
    }

    @Test
    fun `a project is created trimmed and stamped`() = runTest {
        val saved = slot<Project>()

        val id = useCase.createProject("Q1 planning")

        coVerify { projectRepository.upsert(capture(saved)) }
        assertThat(id).isNotNull()
        assertThat(saved.captured.name).isEqualTo("Q1 planning")
        assertThat(saved.captured.createdAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `renaming a project writes the new name once`() = runTest {
        val saved = slot<Project>()

        useCase.renameProject(project(), "Q2 planning")

        coVerify(exactly = 1) { projectRepository.upsert(capture(saved)) }
        assertThat(saved.captured.name).isEqualTo("Q2 planning")
    }

    @Test
    fun `deleting a project touches nothing else`() = runTest {
        useCase.deleteProject(PROJECT_ID)

        coVerify { projectRepository.delete(PROJECT_ID) }
        coVerify(exactly = 0) { habitRepository.delete(any()) }
        coVerify(exactly = 0) { tagRepository.delete(any()) }
    }

    @Test
    fun `a blank project name never reaches storage`() = runTest {
        coEvery { projectRepository.upsert(any()) } returns Unit

        val id = useCase.createProject("")

        assertThat(id).isNull()
        coVerify(exactly = 0) { projectRepository.upsert(any()) }
    }

    @Test
    fun `renaming a habit trims the word and keeps its place in the week`() = runTest {
        val saved = slot<Habit>()

        useCase.renameHabit(habit(sortIndex = 3.0), "  Walk  ")

        coVerify { habitRepository.upsert(capture(saved)) }
        assertThat(saved.captured.name).isEqualTo("Walk")
        assertThat(saved.captured.sortIndex).isEqualTo(3.0)
        assertThat(saved.captured.updatedAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `a blank habit rename writes nothing at all`() = runTest {
        useCase.renameHabit(habit(), "   ")

        coVerify(exactly = 0) { habitRepository.upsert(any()) }
    }

    @Test
    fun `putting a habit away keeps the row and sets the flag`() = runTest {
        val saved = slot<Habit>()

        useCase.archiveHabit(habit())

        coVerify { habitRepository.upsert(capture(saved)) }
        assertThat(saved.captured.isArchived).isTrue()
        assertThat(saved.captured.id).isEqualTo(HABIT_ID)
        assertThat(saved.captured.updatedAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `reordering writes only the rows that actually moved`() = runTest {
        useCase.reorderHabits(
            listOf(
                habit(id = "a", sortIndex = 0.0),
                habit(id = "b", sortIndex = 2.0),
                habit(id = "c", sortIndex = 5.0),
            ),
        )

        coVerify(exactly = 1) { habitRepository.upsert(match { saved -> saved.id == "b" }) }
        coVerify(exactly = 1) { habitRepository.upsert(match { saved -> saved.sortIndex == 1.0 }) }
        coVerify(exactly = 0) { habitRepository.upsert(match { saved -> saved.id == "a" }) }

        val written = mutableListOf<Habit>()
        coVerify { habitRepository.upsert(capture(written)) }
        assertThat(written.map { habit -> habit.id }).containsExactly("b", "c").inOrder()
        assertThat(written.map { habit -> habit.sortIndex }).containsExactly(1.0, 2.0).inOrder()
    }

    private fun habit(id: String = HABIT_ID, sortIndex: Double = 0.0): Habit = Habit(
        id = id,
        name = "Walk",
        sortIndex = sortIndex,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private fun tag(): Tag = Tag(
        id = TAG_ID,
        name = "Work",
        tint = TINT,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private fun project(): Project = Project(
        id = PROJECT_ID,
        name = "Q1 planning",
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private companion object {
        const val HABIT_ID = "habit-1"
        const val TAG_ID = "tag-1"
        const val PROJECT_ID = "project-1"
        const val TINT = 2
    }
}
