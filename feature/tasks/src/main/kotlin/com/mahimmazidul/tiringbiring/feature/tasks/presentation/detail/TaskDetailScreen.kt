package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.format.formatTrackedTime
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.ShimmerBox
import com.mahimmazidul.tiringbiring.core.ui.media.VoiceRecorderState
import com.mahimmazidul.tiringbiring.core.ui.media.rememberVoicePlayer
import com.mahimmazidul.tiringbiring.core.ui.media.MicrophoneAccess
import com.mahimmazidul.tiringbiring.core.ui.media.rememberVoiceRecorder
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.transition.sharedElementBounds
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.AddSubtaskRow
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.AttachmentsCard
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.TaskEditSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.PriorityDot
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.priorityColor
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.priorityLabel
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.taskTitleKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBack: () -> Unit,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
    onVoiceNoteRecorded: (filePath: String, durationMillis: Long) -> Unit = { _, _ -> },
    onVoiceNoteDeleted: (VoiceNote) -> Unit = {},
    onTag: (String) -> Unit = {},
    onProject: (String) -> Unit = {},
    onRepeat: (RepeatRule) -> Unit = {},
    onDueDate: (LocalDate?) -> Unit = {},
    onCreateProject: (String) -> Unit = {},
    onAddSubtask: (String) -> Unit = {},
    onEdit: () -> Unit = {},
    onEditIntent: (TaskEditIntent) -> Unit = {},
    onAttach: (label: String, path: String, sizeBytes: Long) -> Unit = { _, _, _ -> },
    onAttachmentRemoved: (TaskAttachment) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter)
            .padding(top = LocalChromeTopInset.current),
    ) {
        val ready = uiState as? TaskDetailUiState.Ready
        DetailTopBar(onBack = onBack, onEdit = if (ready == null) null else onEdit)

        when (uiState) {
            TaskDetailUiState.Loading -> DetailLoading()
            is TaskDetailUiState.Ready -> DetailContent(
                state = uiState,
                onToggleCompletion = onToggleCompletion,
                onDelete = onDelete,
                onVoiceNoteRecorded = onVoiceNoteRecorded,
                onVoiceNoteDeleted = onVoiceNoteDeleted,
                onTag = onTag,
                onProject = onProject,
                onRepeat = onRepeat,
                onDueDate = onDueDate,
                onCreateProject = onCreateProject,
                onAddSubtask = onAddSubtask,
                onAttach = onAttach,
                onAttachmentRemoved = onAttachmentRemoved,
            )
        }
    }

    (uiState as? TaskDetailUiState.Ready)?.editor?.let { draft ->
        TaskEditSheet(draft = draft, onIntent = onEditIntent)
    }
}

/** What the task says, what it carries, and how long was spent on it. */
@Composable
private fun WordsSection(
    task: Task,
    attachments: List<TaskAttachment>,
    onAttach: (label: String, path: String, sizeBytes: Long) -> Unit,
    onRemove: (TaskAttachment) -> Unit,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    val tracked = formatTrackedTime(task.spentMillis)
    if (tracked.isNotEmpty()) {
        Text(
            text = stringResource(R.string.task_detail_tracked, tracked),
            style = type.meta,
            color = colors.soft,
        )
    }

    NotesCard(task = task)

    AttachmentsCard(attachments = attachments, onAttach = onAttach, onRemove = onRemove)
}

/** What the task is about, in the words it was written in. */
@Composable
private fun NotesCard(task: Task) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val blank = task.description.isNullOrBlank()

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.task_detail_notes))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = task.description?.takeIf { description -> description.isNotBlank() }
                ?: stringResource(R.string.task_detail_no_description),
            style = type.body,
            color = if (blank) colors.faint else colors.ink,
        )
    }
}

@Composable
private fun DetailTopBar(onBack: () -> Unit, onEdit: (() -> Unit)?) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.task_detail_back),
            onClick = onBack,
            tint = colors.ink,
            background = colors.card,
        )
        // Weighted so the eyebrow gives way first: at 200% text it wraps to two lines, and an
        // unweighted kicker measured ahead of the button would push "Edit" off the screen.
        Kicker(
            text = stringResource(R.string.task_detail_kicker),
            modifier = Modifier.weight(WEIGHT_FILL),
        )

        // A task is written in a hurry, so the words, the note and the priority are all reachable
        // from the screen the task actually lives on.
        if (onEdit != null) {
            PillButton(onClick = onEdit, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.task_detail_edit))
            }
        }
    }
}

@Composable
private fun DetailContent(
    state: TaskDetailUiState.Ready,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
    onVoiceNoteRecorded: (filePath: String, durationMillis: Long) -> Unit,
    onVoiceNoteDeleted: (VoiceNote) -> Unit,
    onTag: (String) -> Unit,
    onProject: (String) -> Unit,
    onRepeat: (RepeatRule) -> Unit,
    onDueDate: (LocalDate?) -> Unit,
    onCreateProject: (String) -> Unit,
    onAddSubtask: (String) -> Unit,
    onAttach: (label: String, path: String, sizeBytes: Long) -> Unit,
    onAttachmentRemoved: (TaskAttachment) -> Unit,
) {
    val task = state.task
    val voiceNotes = state.voiceNotes
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val spacing = TiringTheme.spacing

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = task.title,
            style = type.display,
            color = colors.ink,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.sharedElementBounds(taskTitleKey(task.id)),
        )

        DetailMeta(task = task)

        WordsSection(
            task = task,
            attachments = state.attachments,
            onAttach = onAttach,
            onRemove = onAttachmentRemoved,
        )

        TaskFactsCard(
            projects = state.projects,
            tags = state.tags,
            projectId = task.projectId,
            tagIds = state.tagIds,
            dueAt = task.dueAt,
            repeat = task.repeat,
            onProject = onProject,
            onTag = onTag,
            onDueDate = onDueDate,
            onRepeat = onRepeat,
            onCreateProject = onCreateProject,
        )

        AddSubtaskRow(onAdd = onAddSubtask)

        VoiceNoteCard(
            notes = voiceNotes,
            onRecorded = onVoiceNoteRecorded,
            onDeleted = onVoiceNoteDeleted,
        )

        TimestampRow(task = task)

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))

        DetailActions(
            task = task,
            onToggleCompletion = onToggleCompletion,
            onDelete = onDelete,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * The place for a recording: one microphone, the notes already kept, and a player that only ever
 * plays one at a time. Recording asks for the microphone the first time it is used and says so
 * when it is refused, rather than silently doing nothing.
 */
@Composable
private fun VoiceNoteCard(
    notes: List<VoiceNote>,
    onRecorded: (filePath: String, durationMillis: Long) -> Unit,
    onDeleted: (VoiceNote) -> Unit,
) {
    val recorder = rememberVoiceRecorder()
    val player = rememberVoicePlayer()

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(
            text = stringResource(R.string.task_detail_voice),
        )

        Spacer(modifier = Modifier.height(10.dp))

        RecorderControls(
            recorder = recorder,
            noteCount = notes.size,
            onStart = player.stop,
            onRecorded = onRecorded,
        )

        notes.forEach { note ->
            Spacer(modifier = Modifier.height(8.dp))
            VoiceNoteRow(
                note = note,
                isPlaying = player.playingId == note.id,
                onToggle = { player.toggle(note.id, note.filePath) },
                onDelete = {
                    if (player.playingId == note.id) player.stop()
                    onDeleted(note)
                },
            )
        }
    }
}

/** Record, stop, and the running clock that tells you it is still going. */
@Composable
private fun RecorderControls(
    recorder: VoiceRecorderState,
    noteCount: Int,
    onStart: () -> Unit,
    onRecorded: (filePath: String, durationMillis: Long) -> Unit,
) {
    var elapsed by remember { mutableLongStateOf(0L) }

    LaunchedEffect(recorder.isRecording) {
        elapsed = 0L
        while (recorder.isRecording) {
            delay(TICK_MILLIS)
            elapsed += TICK_MILLIS
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RecordButton(
            recorder = recorder,
            elapsed = elapsed,
            onStart = onStart,
            onRecorded = onRecorded,
            onStopped = { elapsed = 0L },
        )

        when {
            recorder.isRecording -> Text(
                text = formatDuration(elapsed),
                style = TiringTheme.type.mono,
                color = TiringTheme.colors.ember,
            )

            recorder.access == MicrophoneAccess.BLOCKED -> Text(
                text = stringResource(R.string.task_detail_voice_blocked),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.faint,
                modifier = Modifier.weight(WEIGHT_FILL),
            )

            else -> NoteCountLabel(count = noteCount)
        }
    }
}

/** The one button: ask for the microphone, start, or stop and keep the file. */
@Composable
private fun RecordButton(
    recorder: VoiceRecorderState,
    elapsed: Long,
    onStart: () -> Unit,
    onRecorded: (filePath: String, durationMillis: Long) -> Unit,
    onStopped: () -> Unit,
) {
    when (recorder.access) {
        MicrophoneAccess.BLOCKED -> {
            PillButton(
                onClick = recorder.openSettings,
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.task_detail_voice_settings))
            }
            return
        }

        MicrophoneAccess.ASK -> {
            PillButton(
                onClick = recorder.requestPermission,
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.task_detail_voice_allow))
            }
            return
        }

        MicrophoneAccess.GRANTED -> Unit
    }

    PillButton(
        onClick = {
            if (recorder.isRecording) {
                recorder.stop()?.let { file -> onRecorded(file.absolutePath, elapsed) }
                onStopped()
            } else {
                onStart()
                recorder.start()
            }
        },
        style = if (recorder.isRecording) PillStyle.Accent else PillStyle.Primary,
        size = PillSize.Small,
    ) {
        Text(
            text = stringResource(
                if (recorder.isRecording) {
                    R.string.task_detail_voice_stop
                } else {
                    R.string.task_detail_voice_record
                },
            ),
        )
    }
}

@Composable
private fun NoteCountLabel(count: Int) {
    Text(
        text = if (count == 0) {
            stringResource(R.string.task_detail_voice_empty)
        } else {
            pluralStringResource(R.plurals.task_detail_voice_count, count, count)
        },
        style = TiringTheme.type.meta,
        color = TiringTheme.colors.faint,
    )
}

@Composable
private fun VoiceNoteRow(
    note: VoiceNote,
    isPlaying: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.sunk, TiringTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PillButton(onClick = onToggle, style = PillStyle.Outline, size = PillSize.Small) {
            Text(
                text = stringResource(
                    if (isPlaying) R.string.task_detail_voice_pause else R.string.task_detail_voice_play,
                ),
            )
        }

        Text(
            text = formatDuration(note.durationMillis),
            style = type.mono,
            color = colors.ink,
            modifier = Modifier.weight(WEIGHT_FILL),
        )

        IconAction(
            icon = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.task_detail_voice_delete),
            onClick = onDelete,
            tint = colors.danger,
        )
    }
}

/** mm:ss — a voice note is never an hour long, and if it is, it still reads. */
private fun formatDuration(millis: Long): String {
    val totalSeconds = millis / MILLIS_PER_SECOND
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return "%d:%02d".format(Locale.getDefault(), minutes, seconds)
}

@Composable
private fun DetailMeta(task: Task) {
    val colors = TiringTheme.colors

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PillChip(
            text = priorityLabel(task.priority),
            fill = priorityColor(task.priority).copy(alpha = CHIP_ALPHA),
            textColor = colors.ink,
            leading = { PriorityDot(task.priority) },
        )

        PillChip(
            text = stringResource(
                if (task.isCompleted) R.string.task_detail_status_done else R.string.task_detail_status_open,
            ),
            fill = (if (task.isCompleted) colors.leaf else colors.accent).copy(alpha = CHIP_ALPHA),
            textColor = colors.ink,
        )
    }
}

@Composable
private fun TimestampRow(task: Task) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(Edges.hairline, colors.line, TiringTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.task_detail_created, DetailDates.format(task.createdAt)),
            style = type.mono,
            color = colors.soft,
        )

        task.dueAt?.let { dueAt ->
            Text(
                text = stringResource(R.string.task_detail_due, DetailDates.format(dueAt)),
                style = type.mono,
                color = colors.soft,
            )
        }
    }
}

private object DetailDates {
    private val pattern = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.getDefault())

    fun format(instant: Instant): String = pattern.format(instant.atZone(ZoneId.systemDefault()))
}

@Composable
private fun DetailActions(
    task: Task,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillButton(onClick = onToggleCompletion, style = PillStyle.Accent, size = PillSize.Medium) {
            Text(
                text = stringResource(
                    if (task.isCompleted) R.string.task_detail_reopen else R.string.task_detail_complete,
                ),
            )
        }

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))

        IconAction(
            icon = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.task_detail_delete),
            onClick = onDelete,
            tint = colors.danger,
            background = colors.tomato.copy(alpha = CHIP_ALPHA),
        )
    }
}

@Composable
private fun DetailLoading() {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md)) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(LOADING_TITLE_HEIGHT),
        )

        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(LOADING_BODY_HEIGHT),
        )
    }
}

private val LOADING_TITLE_HEIGHT = 64.dp
private val LOADING_BODY_HEIGHT = 120.dp
private const val CHIP_ALPHA = 0.28f
private const val WEIGHT_FILL = 1f

@Preview(name = "Task detail", showBackground = true)
@Composable
private fun TaskDetailPreview() {
    val now = Instant.parse("2026-12-25T09:00:00Z")

    TiringBiringTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState.Ready(
                task = Task(
                    id = "1",
                    title = "Call the dentist about the crown",
                    description = "Ask whether the temporary crown can wait until the new year.",
                    priority = Priority.P1,
                    dueAt = now,
                    createdAt = now,
                    updatedAt = now,
                ),
            ),
            onBack = {},
            onToggleCompletion = {},
            onDelete = {},
        )
    }
}

private const val TICK_MILLIS = 200L
private const val MILLIS_PER_SECOND = 1000L
private const val SECONDS_PER_MINUTE = 60L
