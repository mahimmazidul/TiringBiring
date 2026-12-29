package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskTemplateRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.io.File
import java.nio.file.Files
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TaskExtrasUseCasesTest {

    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(fixedInstant, ZoneId.of("Asia/Dhaka")))

    private val attachments: TaskAttachmentRepository = mockk(relaxed = true)
    private val templates: TaskTemplateRepository = mockk(relaxed = true)

    @Test
    fun `an attachment without a name is refused`() = runTest {
        val result = AddTaskAttachmentUseCase(attachments, clockProvider)(
            taskId = TASK_ID,
            label = "   ",
            path = "/tmp/receipt.pdf",
            sizeBytes = BYTES,
        )

        assertThat(result.isFailure).isTrue()
        coVerify(exactly = 0) { attachments.add(any()) }
    }

    @Test
    fun `an attachment is stamped and stored`() = runTest {
        val stored = slot<TaskAttachment>()
        coEvery { attachments.add(capture(stored)) } returns Unit

        val result = AddTaskAttachmentUseCase(attachments, clockProvider)(
            taskId = TASK_ID,
            label = "  receipt.pdf  ",
            path = "/tmp/receipt.pdf",
            sizeBytes = BYTES,
        )

        assertThat(result.isSuccess).isTrue()
        assertThat(stored.captured.label).isEqualTo("receipt.pdf")
        assertThat(stored.captured.createdAt).isEqualTo(fixedInstant)
        assertThat(stored.captured.taskId).isEqualTo(TASK_ID)
    }

    @Test
    fun `removing an attachment removes the copy on disk too`() = runTest {
        val copy = Files.createTempFile("attachment", ".pdf").toFile()
        assertThat(copy.exists()).isTrue()

        DeleteTaskAttachmentUseCase(attachments)(attachmentIn(copy))

        assertThat(copy.exists()).isFalse()
        coVerify { attachments.delete(ATTACHMENT_ID) }
    }

    @Test
    fun `a blank title is not a shape worth keeping`() = runTest {
        val result = SaveTaskTemplateUseCase(templates, clockProvider)(title = "  ")

        assertThat(result.isFailure).isTrue()
        coVerify(exactly = 0) { templates.upsert(any()) }
    }

    @Test
    fun `saving the same words twice keeps one shape`() = runTest {
        val existing = TaskTemplate(
            id = TEMPLATE_ID,
            title = "Weekly review",
            priority = Priority.P2,
            createdAt = fixedInstant,
        )
        coEvery { templates.observeTemplates() } returns flowOf(listOf(existing))
        val stored = slot<TaskTemplate>()
        coEvery { templates.upsert(capture(stored)) } returns Unit

        val result = SaveTaskTemplateUseCase(templates, clockProvider)(
            title = "  weekly review  ",
            priority = Priority.P1,
        )

        assertThat(result.getOrNull()).isEqualTo(TEMPLATE_ID)
        assertThat(stored.captured.id).isEqualTo(TEMPLATE_ID)
        assertThat(stored.captured.priority).isEqualTo(Priority.P1)
    }

    private fun attachmentIn(file: File): TaskAttachment = TaskAttachment(
        id = ATTACHMENT_ID,
        taskId = TASK_ID,
        label = file.name,
        path = file.absolutePath,
        sizeBytes = BYTES,
        createdAt = fixedInstant,
    )

    private companion object {
        const val TASK_ID = "task-1"
        const val ATTACHMENT_ID = "attachment-1"
        const val TEMPLATE_ID = "template-1"
        const val BYTES = 2048L
    }
}
