package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.domain.repository.VoiceNoteRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.usecase.AddTaskAttachmentUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteTaskAttachmentUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveTaskAttachmentsUseCase
import java.io.File
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * The two things a task can carry that are files: recordings made on the spot, and files picked from
 * the phone. Both are copies in the app's own directory, and both take the copy with them when the
 * row goes.
 *
 * It sits apart from the view model because that class was already carrying the task, its project,
 * its tags, its repeat rule, its dates and its edit sheet.
 */
class TaskMediaHost(
    private val taskId: String,
    private val voiceNotes: VoiceNoteRepository,
    private val observeAttachments: ObserveTaskAttachmentsUseCase,
    private val addAttachment: AddTaskAttachmentUseCase,
    private val removeAttachment: DeleteTaskAttachmentUseCase,
    private val clockProvider: ClockProvider,
    private val scope: CoroutineScope,
) {

    fun voiceNotes(): Flow<List<VoiceNote>> = voiceNotes.observeForTask(taskId)

    fun attachments(): Flow<List<TaskAttachment>> = observeAttachments(taskId)

    /** The file is already on disk when this is called; the row is what makes it belong. */
    fun recordVoiceNote(filePath: String, durationMillis: Long) {
        val note = VoiceNote(
            id = UUID.randomUUID().toString(),
            taskId = taskId,
            filePath = filePath,
            durationMillis = durationMillis,
            createdAt = clockProvider.now(),
        )
        scope.launch { voiceNotes.add(note) }
    }

    fun forgetVoiceNote(note: VoiceNote) {
        scope.launch {
            voiceNotes.delete(note.id)
            // The row is the only pointer to the file, so the file goes with it.
            File(note.filePath).delete()
        }
    }

    fun attach(label: String, path: String, sizeBytes: Long) {
        scope.launch { addAttachment(taskId = taskId, label = label, path = path, sizeBytes = sizeBytes) }
    }

    fun detach(attachment: TaskAttachment) {
        scope.launch { removeAttachment(attachment) }
    }
}

/** Builds a host for one screen, so the view model takes a factory rather than five arguments. */
class TaskMediaHostFactory @Inject constructor(
    private val voiceNotes: VoiceNoteRepository,
    private val observeAttachments: ObserveTaskAttachmentsUseCase,
    private val addAttachment: AddTaskAttachmentUseCase,
    private val removeAttachment: DeleteTaskAttachmentUseCase,
    private val clockProvider: ClockProvider,
) {

    fun create(scope: CoroutineScope, taskId: String): TaskMediaHost = TaskMediaHost(
        taskId = taskId,
        voiceNotes = voiceNotes,
        observeAttachments = observeAttachments,
        addAttachment = addAttachment,
        removeAttachment = removeAttachment,
        clockProvider = clockProvider,
        scope = scope,
    )
}
