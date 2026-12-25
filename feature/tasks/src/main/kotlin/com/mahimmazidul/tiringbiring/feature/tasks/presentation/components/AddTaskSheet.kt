package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R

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
        containerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text(
                text = stringResource(R.string.tasks_editor_title),
                style = TiringTheme.typography.headlineSmall,
                color = colors.ink,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.tasks_editor_field_label)) },
                placeholder = { Text(text = stringResource(R.string.tasks_editor_field_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { if (canSubmit) onCreate(title, priority) },
                ),
            )

            Text(
                text = stringResource(R.string.tasks_editor_priority),
                style = TiringTheme.typography.labelMedium,
                color = colors.mist,
            )

            PriorityPicker(selected = priority, onSelect = { priority = it })

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                TiringTextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.tasks_editor_cancel))
                }

                TiringButton(
                    onClick = { onCreate(title, priority) },
                    enabled = canSubmit,
                ) {
                    Text(text = stringResource(R.string.tasks_editor_save))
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
    Row(horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        Priority.entries.forEach { priority ->
            FilterChip(
                selected = priority == selected,
                onClick = { onSelect(priority) },
                label = { Text(text = labelFor(priority)) },
            )
        }
    }
}

@Composable
private fun labelFor(priority: Priority): String = stringResource(
    when (priority) {
        Priority.P1 -> R.string.tasks_priority_p1
        Priority.P2 -> R.string.tasks_priority_p2
        Priority.P3 -> R.string.tasks_priority_p3
        Priority.P4 -> R.string.tasks_priority_p4
    },
)
