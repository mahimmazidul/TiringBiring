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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskEditDraft
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskEditIntent

/**
 * Everything about a task that used to be fixed at birth: the words, the note underneath them, and
 * the priority. A task is created in a hurry, so it has to be possible to come back and fix it
 * without deleting it and writing it again.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditSheet(
    draft: TaskEditDraft,
    onIntent: (TaskEditIntent) -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onIntent(TaskEditIntent.Close) },
        sheetState = sheetState,
        containerColor = colors.card,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Kicker(text = stringResource(R.string.task_edit_kicker))

            Text(
                text = stringResource(R.string.task_edit_title),
                style = TiringTheme.type.title,
                color = colors.ink,
            )

            PaperTextField(
                value = draft.title,
                onValueChange = { onIntent(TaskEditIntent.TitleChanged(it)) },
                label = stringResource(R.string.task_edit_field_title),
                placeholder = stringResource(R.string.tasks_editor_field_placeholder),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            PaperTextField(
                value = draft.notes,
                onValueChange = { onIntent(TaskEditIntent.NotesChanged(it)) },
                label = stringResource(R.string.task_edit_field_notes),
                placeholder = stringResource(R.string.task_edit_notes_hint),
                singleLine = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                keyboardActions = KeyboardActions.Default,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Kicker(text = stringResource(R.string.task_edit_priority))
                PriorityPills(
                    selected = draft.priority,
                    onSelect = { onIntent(TaskEditIntent.PriorityChanged(it)) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PillButton(
                    onClick = { onIntent(TaskEditIntent.Save) },
                    style = PillStyle.Accent,
                    size = PillSize.Medium,
                    enabled = draft.canSave,
                ) {
                    Text(text = stringResource(R.string.task_edit_save))
                }

                PillButton(
                    onClick = { onIntent(TaskEditIntent.Close) },
                    style = PillStyle.Ghost,
                    size = PillSize.Medium,
                ) {
                    Text(
                        text = stringResource(R.string.task_edit_cancel),
                        color = colors.soft,
                    )
                }
            }
        }
    }
}

@Composable
private fun PriorityPills(selected: Priority, onSelect: (Priority) -> Unit) {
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
