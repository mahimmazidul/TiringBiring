package com.mahimmazidul.tiringbiring.feature.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.reminders.R
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RemindersScreen(
    uiState: RemindersUiState,
    onIntent: (RemindersIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        PageIntro(
            eyebrow = stringResource(R.string.reminders_eyebrow),
            title = stringResource(R.string.reminders_title),
            description = stringResource(R.string.reminders_description),
        )

        Spacer(modifier = Modifier.height(spacing.md))

        SmartInput(
            uiState = uiState,
            onInputChanged = { onIntent(RemindersIntent.InputChanged(it)) },
            onSave = { onIntent(RemindersIntent.Save) },
        )

        Spacer(modifier = Modifier.height(spacing.md))

        ReminderList(uiState = uiState, onIntent = onIntent)
    }
}

@Composable
private fun SmartInput(
    uiState: RemindersUiState,
    onInputChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    OutlinedTextField(
        value = uiState.input,
        onValueChange = onInputChanged,
        label = { Text(text = stringResource(R.string.reminders_input_label)) },
        placeholder = { Text(text = stringResource(R.string.reminders_input_hint)) },
        supportingText = {
            val preview = uiState.preview
            Text(
                text = when {
                    preview == null -> stringResource(R.string.reminders_input_help)
                    preview.repeatLabel != null ->
                        "${preview.title} · ${preview.whenLabel} · ${preview.repeatLabel}"
                    else -> "${preview.title} · ${preview.whenLabel}"
                },
                color = if (preview == null) colors.mist else colors.sage,
            )
        },
        modifier = Modifier.fillMaxWidth(),
    )

    Row(
        modifier = Modifier.padding(top = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        TiringButton(onClick = onSave, enabled = uiState.canSave) {
            Text(text = stringResource(R.string.reminders_save))
        }
    }
}

@Composable
private fun ReminderList(
    uiState: RemindersUiState,
    onIntent: (RemindersIntent) -> Unit,
) {
    val spacing = TiringTheme.spacing

    if (uiState.isEmpty) {
        AnimatedEmptyState(
            title = stringResource(R.string.reminders_empty_title),
            body = stringResource(R.string.reminders_empty_body),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
        contentPadding = PaddingValues(bottom = spacing.xxl),
    ) {
        if (uiState.hasMissed) {
            missedHeader(count = uiState.missed.size)
            items(items = uiState.missed, key = Task::id) { task ->
                MissedTaskRow(task = task, modifier = Modifier.animateItem())
            }
        }

        item {
            Text(
                text = stringResource(R.string.reminders_upcoming),
                style = TiringTheme.typography.labelMedium,
                color = TiringTheme.colors.mist,
                modifier = Modifier.padding(top = spacing.sm),
            )
        }

        items(items = uiState.upcoming, key = Reminder::id) { reminder ->
            ReminderRow(
                reminder = reminder,
                onComplete = { onIntent(RemindersIntent.Complete(reminder.id)) },
                onSnooze = { onIntent(RemindersIntent.Snooze(reminder.id)) },
                onDelete = { onIntent(RemindersIntent.Delete(reminder.id)) },
            )
        }
    }
}

private fun LazyListScope.missedHeader(count: Int) {
    item {
        Text(
            text = stringResource(R.string.reminders_missed, count),
            style = TiringTheme.typography.labelMedium,
            color = TiringTheme.colors.danger,
        )
    }
}

@Composable
private fun MissedTaskRow(task: Task, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = task.title,
            style = TiringTheme.typography.bodyMedium,
            color = colors.ink,
            modifier = Modifier.fillMaxWidth(FRACTION_FULL),
        )
    }
}

@Composable
private fun ReminderRow(
    reminder: Reminder,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            Text(
                text = reminder.title,
                style = TiringTheme.typography.titleSmall,
                color = colors.ink,
            )
            Text(
                text = reminderTimeLabel(reminder),
                style = TiringTheme.typography.labelSmall,
                color = colors.lavender,
            )

            val repeatLabel = reminder.repeat.repeatLabel()
            if (repeatLabel != null) {
                Text(
                    text = repeatLabel,
                    style = TiringTheme.typography.labelSmall,
                    color = colors.mist,
                )
            }
        }

        TiringTextButton(onClick = onSnooze) {
            Text(text = stringResource(R.string.reminders_snooze))
        }

        TiringTextButton(onClick = onComplete) {
            Text(text = stringResource(R.string.reminders_done))
        }

        TiringTextButton(onClick = onDelete) {
            Text(text = stringResource(R.string.reminders_delete))
        }
    }
}

private fun reminderTimeLabel(reminder: Reminder): String =
    reminder.remindAt.atZone(ZoneId.systemDefault()).format(timeFormat)

private fun ReminderRepeat.repeatLabel(): String? = when (this) {
    ReminderRepeat.NONE -> null
    ReminderRepeat.DAILY -> "every day"
    ReminderRepeat.WEEKLY -> "every week"
    ReminderRepeat.MONTHLY -> "every month"
}

private val timeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.UK)

private const val WEIGHT_FILL = 1f
private const val FRACTION_FULL = 1f
