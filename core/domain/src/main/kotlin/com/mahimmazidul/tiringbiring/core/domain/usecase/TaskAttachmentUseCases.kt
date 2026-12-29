package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.repository.TaskAttachmentRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import java.io.File
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTaskAttachmentsUseCase @Inject constructor(
    private val repository: TaskAttachmentRepository,
) {
    operator fun invoke(taskId: String): Flow<List<TaskAttachment>> =
        repository.observeForTask(taskId)
}

/** Records a file that has already been copied into the app's own directory. */
class AddTaskAttachmentUseCase @Inject constructor(
    private val repository: TaskAttachmentRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        taskId: String,
        label: String,
        path: String,
        sizeBytes: Long,
    ): Result<String> {
        val name = label.trim().ifEmpty { return Result.failure(BlankLabelException()) }

        val attachment = TaskAttachment(
            id = UUID.randomUUID().toString(),
            taskId = taskId,
            label = name,
            path = path,
            sizeBytes = sizeBytes,
            createdAt = clockProvider.now(),
        )

        repository.add(attachment)
        return Result.success(attachment.id)
    }

    class BlankLabelException : IllegalArgumentException("An attachment needs a name")
}

/** Taking a file off a task takes the copy with it, the way a deleted voice note does. */
class DeleteTaskAttachmentUseCase @Inject constructor(
    private val repository: TaskAttachmentRepository,
) {
    suspend operator fun invoke(attachment: TaskAttachment) {
        repository.delete(attachment.id)
        File(attachment.path).delete()
    }
}
