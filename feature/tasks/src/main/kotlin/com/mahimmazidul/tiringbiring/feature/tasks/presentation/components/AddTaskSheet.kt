package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.VoiceButton
import com.mahimmazidul.tiringbiring.core.ui.components.rememberDictation
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheet(
    onDismiss: () -> Unit,
    onCreate: (title: String, priority: Priority) -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by rememberSaveable { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.P4) }
    val canSubmit = title.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Kicker(text = stringResource(R.string.tasks_editor_kicker), dotColor = colors.accent)

            Text(
                text = stringResource(R.string.tasks_editor_title),
                style = TiringTheme.type.title,
                color = colors.ink,
            )

            TitleField(
                title = title,
                onTitleChange = { title = it },
                onDone = { if (canSubmit) onCreate(title, priority) },
            )

            Kicker(text = stringResource(R.string.tasks_editor_priority))

            PriorityPicker(selected = priority, onSelect = { priority = it })

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PillButton(
                    onClick = { onCreate(title, priority) },
                    style = PillStyle.Accent,
                    size = PillSize.Medium,
                    enabled = canSubmit,
                ) {
                    Text(text = stringResource(R.string.tasks_editor_save))
                }

                PillButton(onClick = onDismiss, style = PillStyle.Ghost, size = PillSize.Medium) {
                    Text(text = stringResource(R.string.tasks_editor_cancel), color = colors.soft)
                }
            }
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
