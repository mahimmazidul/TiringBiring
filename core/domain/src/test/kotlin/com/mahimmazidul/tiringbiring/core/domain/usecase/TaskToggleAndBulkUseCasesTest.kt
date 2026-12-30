package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.repository.TagRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TaskToggleAndBulkUseCasesTest {

    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))
    private val taskRepository: TaskRepository = mockk(relaxed = true)
    private val attachmentRepository: TaskAttachmentRepository = mockk(relaxed = true)
    private val tagRepository: TagRepository = mockk(relaxed = true)
    private val voiceNoteRepository: VoiceNoteRepository = mockk(relaxed = true)

    @Test
    fun `completing an open task stamps the clock`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns openTask()
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify { taskRepository.setCompleted(taskId = TASK_ID, completedAt = fixedInstant) }
    }

    @Test
    fun `toggling a completed task clears the completion stamp`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns openTask().copy(
            isCompleted = true,
            completedAt = fixedInstant.minusSeconds(60),
        )
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify { taskRepository.setCompleted(taskId = TASK_ID, completedAt = null) }
    }

    @Test
    fun `toggling a task that no longer exists writes nothing`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns null
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify(exactly = 0) { taskRepository.setCompleted(any(), any()) }
    }

    @Test
    fun `completing a one-off task puts nothing back on the board`() = runTest {
        coEvery { taskRepository.findTask(TASK_ID) } returns openTask()
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify(exactly = 0) { taskRepository.upsert(any()) }
    }

    @Test
    fun `completing a repeating task rolls the next one onto its own day`() = runTest {
        // The fixture's clock reads Friday 25 December 2026, 10:30 in Dhaka.
        val friday = LocalDate.of(2026, 12, 25)
        val repeating = openTask().copy(
            dueAt = friday.atTime(18, 0).atZone(ZONE).toInstant(),
            repeat = RepeatRule.Weekdays(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
        )
        coEvery { taskRepository.findTask(TASK_ID) } returns repeating
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify {
            taskRepository.upsert(
                match<Task> { rolled ->
                    val due = rolled.dueAt?.atZone(ZONE)
                    rolled.id != TASK_ID &&
                        !rolled.isCompleted &&
                        rolled.completedAt == null &&
                        rolled.spentMillis == 0L &&
                        rolled.repeat == repeating.repeat &&
                        due?.dayOfWeek == DayOfWeek.MONDAY &&
                        due?.toLocalDate() == LocalDate.of(2026, 12, 28) &&
                        due?.toLocalTime() == LocalTime.of(18, 0)
                },
            )
        }
    }

    @Test
    fun `completing a daily task rolls the next one onto tomorrow`() = runTest {
        val friday = LocalDate.of(2026, 12, 25)
        val daily = openTask().copy(
            dueAt = friday.atTime(MORNING_HOUR, 0).atZone(ZONE).toInstant(),
            repeat = RepeatRule.Every(1),
        )
        coEvery { taskRepository.findTask(TASK_ID) } returns daily
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify {
            taskRepository.upsert(
                match<Task> { rolled ->
                    rolled.dueAt?.atZone(ZONE)?.toLocalDate() == LocalDate.of(2026, 12, 26) &&
                        rolled.repeat == daily.repeat
                },
            )
        }
    }

    @Test
    fun `completing a task on a run-and-rest rule keeps the run going`() = runTest {
        // Three days on and two off, anchored on the fixture's Friday, so Saturday is still inside
        // the run. The rest days are the recurrence engine's business, and they are tested there.
        val friday = LocalDate.of(2026, 12, 25)
        val cycle = openTask().copy(
            dueAt = friday.atTime(MORNING_HOUR, 0).atZone(ZONE).toInstant(),
            repeat = RepeatRule.Cycle(on = 3, off = 2),
        )
        coEvery { taskRepository.findTask(TASK_ID) } returns cycle
        val useCase = ToggleTaskCompletionUseCase(taskRepository, clockProvider)

        useCase(TASK_ID)

        coVerify {
            taskRepository.upsert(
                match<Task> { rolled ->
                    rolled.dueAt?.atZone(ZONE)?.toLocalDate() == LocalDate.of(2026, 12, 26) &&
                        rolled.repeat == cycle.repeat
                },
            )
        }
    }

    @Test
    fun `deleting an empty list never reaches storage`() = runTest {
        DeleteTasksUseCase(taskRepository, attachmentRepository, voiceNoteRepository)(emptyList())

        coVerify(exactly = 0) { taskRepository.delete(any()) }
    }

    @Test
    fun `deleting a selection hands the whole list over once`() = runTest {
        val tasks = listOf(openTask(), openTask(id = "task-2"))

        DeleteTasksUseCase(taskRepository, attachmentRepository, voiceNoteRepository)(tasks)

        coVerify(exactly = 1) { taskRepository.delete(tasks) }
    }

    @Test
    fun `deleting a task takes its attached copies with it`() = runTest {
        val tasks = listOf(openTask(id = TASK_ID))
        coEvery { attachmentRepository.pathsForTask(TASK_ID) } returns listOf(MISSING_PATH)

        DeleteTasksUseCase(taskRepository, attachmentRepository, voiceNoteRepository)(tasks)

        coVerify { attachmentRepository.pathsForTask(TASK_ID) }
        coVerify { taskRepository.delete(tasks) }
    }

    @Test
    fun `a board delete holds everything the task carried`() = runTest {
        val tasks = listOf(openTask(id = TASK_ID))
        coEvery { attachmentRepository.attachmentsForTask(TASK_ID) } returns listOf(attachment())
        coEvery { tagRepository.tagIdsForTask(TASK_ID) } returns listOf(TAG_ID)

        val held = UndoableDeleteUseCase(
            taskRepository,
            attachmentRepository,
            tagRepository,
            voiceNoteRepository,
        ).hold(tasks)

        assertThat(held.attachments).hasSize(1)
        assertThat(held.tagIds[TASK_ID].orEmpty()).containsExactly(TAG_ID)
        coVerify { taskRepository.delete(tasks) }
    }

    @Test
    fun `restoring an undo writes every task back individually`() = runTest {
        val tasks = listOf(openTask(), openTask(id = "task-2"))

        RestoreTasksUseCase(
            taskRepository,
            attachmentRepository,
            tagRepository,
            voiceNoteRepository,
        )(DeletedTasks(tasks, emptyList()))

        coVerify(exactly = 1) { taskRepository.upsert(tasks[0]) }
        coVerify(exactly = 1) { taskRepository.upsert(tasks[1]) }
    }

    @Test
    fun `restoring an undo puts the attachments and the tags back with the task`() = runTest {
        val tasks = listOf(openTask(id = TASK_ID))
        val held = DeletedTasks(
            tasks = tasks,
            attachments = listOf(attachment()),
            tagIds = mapOf(TASK_ID to listOf(TAG_ID)),
        )

        RestoreTasksUseCase(
            taskRepository,
            attachmentRepository,
            tagRepository,
            voiceNoteRepository,
        )(held)

        coVerify { taskRepository.upsert(tasks[0]) }
        coVerify { attachmentRepository.add(held.attachments[0]) }
        coVerify { tagRepository.setTaskTags(TASK_ID, listOf(TAG_ID)) }
    }

    @Test
    fun `a lapsed undo lets the copies go`() {
        val held = DeletedTasks(tasks = listOf(openTask()), attachments = listOf(attachment()))

        // Nothing to delete on disk in a test, and a missing file is not an error.
        UndoableDeleteUseCase(
            taskRepository,
            attachmentRepository,
            tagRepository,
            voiceNoteRepository,
        ).discard(held)
    }

    @Test
    fun `holding an empty list never touches storage`() = runTest {
        val held = UndoableDeleteUseCase(
            taskRepository,
            attachmentRepository,
            tagRepository,
            voiceNoteRepository,
        ).hold(emptyList())

        assertThat(held.isEmpty).isTrue()
        coVerify(exactly = 0) { taskRepository.delete(any()) }
    }

    private fun attachment(): TaskAttachment = TaskAttachment(
        id = "attachment-1",
        taskId = TASK_ID,
        label = "bloods.pdf",
        path = MISSING_PATH,
        sizeBytes = 12L,
        createdAt = fixedInstant,
    )

    private fun openTask(id: String = TASK_ID): Task = Task(
        id = id,
        title = "Water the plants",
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private companion object {
        const val TASK_ID = "task-1"
        const val TAG_ID = "tag-1"
        const val MORNING_HOUR = 9
        val ZONE: ZoneId = ZoneId.of("Asia/Dhaka")
    }
}

private const val MISSING_PATH = "/nonexistent/attachment.pdf"
