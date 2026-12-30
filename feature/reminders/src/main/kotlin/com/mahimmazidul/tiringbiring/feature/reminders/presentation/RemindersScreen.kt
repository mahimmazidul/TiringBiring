package com.mahimmazidul.tiringbiring.feature.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.Dictation
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.VoiceButton
import com.mahimmazidul.tiringbiring.core.ui.components.rememberDictation
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.reminders.R
import java.time.Instant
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        contentPadding = PaddingValues(
            top = spacing.sm + LocalChromeTopInset.current,
            bottom = spacing.xxl + spacing.xl,
        ),
    ) {
        item {
            PageIntro(
                kicker = stringResource(R.string.reminders_kicker),
                title = stringResource(R.string.reminders_heading),
                accent = stringResource(R.string.reminders_heading_accent),
                description = stringResource(R.string.reminders_description),
            )
        }

        item {
            SmartInput(
                uiState = uiState,
                onInputChanged = { onIntent(RemindersIntent.InputChanged(it)) },
                onSave = { onIntent(RemindersIntent.Save) },
            )
        }

        reminderList(uiState = uiState, onIntent = onIntent)
    }
}

/** The composer reads like a sentence, with what it understood pinned underneath. */
@Composable
private fun SmartInput(
    uiState: RemindersUiState,
    onInputChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val preview = uiState.preview

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(
            text = stringResource(R.string.reminders_input_label),
        )

        Spacer(modifier = Modifier.height(10.dp))

        val dictation = rememberDictation(
            prompt = stringResource(R.string.reminders_input_dictate_prompt),
        ) { spoken -> onInputChanged(spoken) }

        ComposerField(
            value = uiState.input,
            hint = stringResource(R.string.reminders_input_hint),
            onValueChange = onInputChanged,
            dictation = dictation,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = understoodText(preview),
            style = type.meta,
            color = if (preview == null) colors.faint else colors.leaf,
        )

        Spacer(modifier = Modifier.height(14.dp))

        ComposerActions(uiState = uiState, onSave = onSave)
    }
}

/** What the parser understood, or the hint when it understood nothing yet. */
@Composable
private fun understoodText(preview: ReminderPreview?): String = when {
    preview == null -> stringResource(R.string.reminders_input_help)
    preview.repeatLabel != null ->
        "${preview.title} · ${preview.whenLabel} · ${preview.repeatLabel}"
    else -> "${preview.title} · ${preview.whenLabel}"
}

@Composable
private fun ComposerField(
    value: String,
    hint: String,
    onValueChange: (String) -> Unit,
    dictation: Dictation,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.paper, TiringTheme.shapes.medium)
            .border(
                Edges.hairline,
                if (value.isNotEmpty()) colors.accent else colors.line,
                TiringTheme.shapes.medium,
            )
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.weight(WEIGHT_FILL)) {
            if (value.isEmpty()) {
                Text(text = hint, style = type.body, color = colors.faint)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = type.body.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (dictation.available) {
            VoiceButton(
                contentDescription = stringResource(R.string.reminders_input_dictate),
                listening = dictation.listening,
                onClick = dictation.start,
            )
        }
    }

    if (dictation.failed) {
        Text(
            text = stringResource(R.string.reminders_input_dictate_failed),
            style = type.meta,
            color = colors.faint,
        )
    }
}

@Composable
private fun ComposerActions(uiState: RemindersUiState, onSave: () -> Unit) {
    val colors = TiringTheme.colors

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PillButton(
            onClick = onSave,
            style = PillStyle.Accent,
            size = PillSize.Small,
            enabled = uiState.canSave,
        ) {
            Text(text = stringResource(R.string.reminders_save))
        }

        if (uiState.hasMissed) {
            PillChip(
                text = stringResource(R.string.reminders_missed, uiState.missed.size),
                fill = colors.tomato.copy(alpha = MISSED_ALPHA),
                textColor = colors.ink,
            )
        }
    }
}

private fun LazyListScope.reminderList(
    uiState: RemindersUiState,
    onIntent: (RemindersIntent) -> Unit,
) {
    if (uiState.isEmpty) {
        item { EmptyReminders() }
        return
    }

    if (uiState.hasMissed) {
        item { SectionKicker(stringResource(R.string.reminders_missed, uiState.missed.size), danger = true) }
        items(items = uiState.missed, key = Task::id) { task ->
            MissedTaskRow(task = task, modifier = Modifier.animateItem())
        }
    }

    if (uiState.upcoming.isNotEmpty()) {
        item {
            SectionKicker(
                text = stringResource(R.string.reminders_upcoming),
                count = uiState.upcoming.size,
            )
        }
        items(items = uiState.upcoming, key = Reminder::id) { reminder ->
            StaggeredEntrance(index = 0, modifier = Modifier.animateItem()) {
                ReminderRow(
                    reminder = reminder,
                    onComplete = { onIntent(RemindersIntent.Complete(reminder.id)) },
                    onSnooze = { onIntent(RemindersIntent.Snooze(reminder.id)) },
                    onDelete = { onIntent(RemindersIntent.Delete(reminder.id)) },
                )
            }
        }
    }
}

@Composable
private fun SectionKicker(text: String, count: Int? = null, danger: Boolean = false) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Kicker(text = text, color = if (danger) colors.tomato else colors.faint)
        if (count != null) {
            PillChip(text = count.toString())
        }
    }
}

@Composable
private fun EmptyReminders() {
    val colors = TiringTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.reminders_empty_title),
            style = TiringTheme.type.title,
            color = colors.ink,
        )
        Text(
            text = stringResource(R.string.reminders_empty_body),
            style = TiringTheme.type.meta,
            color = colors.soft,
        )
    }
}

@Composable
private fun MissedTaskRow(task: Task, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card, TiringTheme.shapes.medium)
            .border(Edges.hairline, colors.tomato.copy(alpha = MISSED_BORDER), TiringTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(DOT_SIZE)
                .background(colors.tomato, CircleShape),
        )
        Text(
            text = task.title,
            style = TiringTheme.type.subtitle,
            color = colors.ink,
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
    val type = TiringTheme.type
    val repeatLabel = reminder.repeat.repeatLabel()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card, TiringTheme.shapes.large)
            .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(DOT_SIZE)
                    .background(colors.accent, CircleShape),
            )
            Text(
                text = reminderTimeLabel(reminder),
                style = type.mono,
                color = colors.soft,
                modifier = Modifier.weight(WEIGHT_FILL),
            )
            if (repeatLabel != null) {
                PillChip(
                    text = repeatLabel.uppercase(),
                    fill = colors.leaf.copy(alpha = MISSED_ALPHA),
                    textColor = colors.ink,
                )
            }
        }

        Text(text = reminder.title, style = type.subtitle, color = colors.ink)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(onClick = onComplete, style = PillStyle.Primary, size = PillSize.Small) {
                Text(text = stringResource(R.string.reminders_done))
            }
            PillButton(onClick = onSnooze, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.reminders_snooze))
            }
            PillButton(onClick = onDelete, style = PillStyle.Ghost, size = PillSize.Small) {
                Text(text = stringResource(R.string.reminders_delete), color = colors.faint)
            }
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

private val DOT_SIZE = 8.dp
private const val WEIGHT_FILL = 1f
private const val MISSED_ALPHA = 0.28f
private const val MISSED_BORDER = 0.45f

@Preview(name = "Reminders", showBackground = true)
@Composable
private fun RemindersScreenPreview() {
    val now = Instant.parse("2026-12-25T09:00:00Z")

    TiringBiringTheme(themeMode = ThemeMode.LIGHT) {
        RemindersScreen(
            uiState = RemindersUiState(
                isLoading = false,
                input = "call mum tomorrow at 6pm",
                preview = ReminderPreview(
                    title = "call mum",
                    whenLabel = "Tomorrow, 18:00",
                    repeatLabel = null,
                    matchedTime = true,
                ),
                upcoming = listOf(
                    Reminder(
                        id = "r1",
                        title = "Water the plants",
                        remindAt = now.plusSeconds(3_600),
                        repeat = ReminderRepeat.DAILY,
                        createdAt = now,
                        updatedAt = now,
                    ),
                ),
                missed = emptyList(),
            ),
            onIntent = {},
        )
    }
}
