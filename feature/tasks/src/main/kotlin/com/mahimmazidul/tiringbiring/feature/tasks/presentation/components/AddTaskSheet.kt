package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.time.TaskRecurrence
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.VoiceButton
import com.mahimmazidul.tiringbiring.core.ui.components.rememberDictation
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TaskDraft
import java.time.LocalDate

/**
 * The four questions a new task is worth asking, in the order they come to mind: what it is, how
 * loudly it asks, which day it is for, and how it comes back. The last two are the ones that were
 * missing, which is why every task used to arrive undated and unrepeatable and had to be fixed up
 * afterwards on its own screen.
 *
 * [initialDue] is how the calendar hands a day over: tapping "add" on a Tuesday opens this sheet
 * already pointed at that Tuesday.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheet(
    onDismiss: () -> Unit,
    onCreate: (TaskDraft) -> Unit,
    initialDue: LocalDate? = null,
) {
    val colors = TiringTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by rememberSaveable { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.P4) }
    var due by remember { mutableStateOf(initialDue) }
    var repeat by remember { mutableStateOf<RepeatRule>(RepeatRule.Once) }

    val save = {
        onCreate(
            TaskDraft(
                title = title,
                priority = priority,
                dueAt = due?.let { day -> TaskRecurrence.instantOn(task = null, date = day) },
                repeat = repeat,
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
    ) {
        AddTaskForm(
            title = title,
            onTitle = { spoken -> title = spoken },
            priority = priority,
            onPriority = { picked -> priority = picked },
            due = due,
            onDue = { day -> due = day },
            repeat = repeat,
            onRepeat = { rule -> repeat = rule },
            onSave = save,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AddTaskForm(
    title: String,
    onTitle: (String) -> Unit,
    priority: Priority,
    onPriority: (Priority) -> Unit,
    due: LocalDate?,
    onDue: (LocalDate?) -> Unit,
    repeat: RepeatRule,
    onRepeat: (RepeatRule) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val canSubmit = title.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenGutter)
            .padding(bottom = spacing.xxl),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Kicker(text = stringResource(R.string.tasks_editor_kicker))

        Text(
            text = stringResource(R.string.tasks_editor_title),
            style = TiringTheme.type.title,
            color = colors.ink,
        )

        TitleField(
            title = title,
            onTitleChange = onTitle,
            onDone = { if (canSubmit) onSave() },
        )

        FieldSection(label = stringResource(R.string.tasks_editor_priority)) {
            PriorityPicker(selected = priority, onSelect = onPriority)
        }

        FieldSection(label = stringResource(R.string.tasks_editor_when)) {
            DueDateField(due = due, onChange = onDue)
        }

        FieldSection(label = stringResource(R.string.tasks_editor_repeats)) {
            RepeatPicker(rule = repeat, onChange = onRepeat)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillButton(
                onClick = onSave,
                style = PillStyle.Accent,
                size = PillSize.Medium,
                enabled = canSubmit,
            ) {
                Text(text = saveLabel(due))
            }

            PillButton(onClick = onDismiss, style = PillStyle.Ghost, size = PillSize.Medium) {
                Text(text = stringResource(R.string.tasks_editor_cancel), color = colors.soft)
            }
        }
    }
}

/** A label that says which day the task is about to land on, because "Add to today" can lie. */
@Composable
private fun saveLabel(due: LocalDate?): String {
    val today = LocalDate.now()
    return if (due == null || due == today) {
        stringResource(R.string.tasks_editor_save)
    } else {
        stringResource(R.string.tasks_editor_save_for, dayWords(due, today))
    }
}

@Composable
private fun FieldSection(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Kicker(text = label)
        content()
    }
}

/**
 * The title, with a microphone when the phone has a recogniser. Dictation appends rather than
 * replaces: it is common to type half a task and say the rest.
 */
@Composable
private fun TitleField(
    title: String,
    onTitleChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    val dictation = rememberDictation(
        prompt = stringResource(R.string.tasks_editor_dictate_prompt),
    ) { spoken ->
        onTitleChange(if (title.isBlank()) spoken else "$title $spoken")
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PaperTextField(
            value = title,
            onValueChange = onTitleChange,
            label = stringResource(R.string.tasks_editor_field_label),
            placeholder = stringResource(R.string.tasks_editor_field_placeholder),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            trailing = if (dictation.available) {
                {
                    VoiceButton(
                        contentDescription = stringResource(R.string.tasks_editor_dictate),
                        listening = dictation.listening,
                        onClick = dictation.start,
                    )
                }
            } else {
                null
            },
        )

        if (dictation.failed) {
            Text(
                text = stringResource(R.string.tasks_editor_dictate_failed),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.faint,
            )
        }
    }
}

@Composable
private fun PriorityPicker(
    selected: Priority,
    onSelect: (Priority) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Priority.entries.forEach { priority ->
            ChoicePill(
                text = priorityLabel(priority),
                active = priority == selected,
                fill = priorityColor(priority),
                onClick = { onSelect(priority) },
            )
        }
    }
}
